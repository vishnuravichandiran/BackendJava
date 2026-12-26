const STORAGE_KEY = 'ollama_backend_url_v1';

export function isNativePlatform() {
  if (typeof window === 'undefined') return false;
  return Boolean(window.Capacitor?.isNativePlatform?.());
}

export function getBackendBaseUrl() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY);
    if (saved && saved.trim()) {
      return saved.trim().replace(/\/+$/, '');
    }
  } catch {
    // Ignore storage errors
  }
  return '';
}

export function setBackendBaseUrl(url) {
  const cleaned = (url || '').trim().replace(/\/+$/, '');
  try {
    if (cleaned) {
      localStorage.setItem(STORAGE_KEY, cleaned);
    } else {
      localStorage.removeItem(STORAGE_KEY);
    }
  } catch {
    // Ignore storage errors
  }
  return cleaned;
}

export function getApiUrl(path) {
  const base = getBackendBaseUrl();
  const normalizedPath = path.startsWith('/') ? path : `/${path}`;
  return base ? `${base}${normalizedPath}` : normalizedPath;
}

export async function checkHealth(overrideBaseUrl) {
  const url = overrideBaseUrl !== undefined
    ? `${overrideBaseUrl.trim().replace(/\/+$/, '')}/api/health`
    : getApiUrl('/api/health');

  if (isNativePlatform() && url.startsWith('/api/')) {
    throw new Error('Set your PC Spring Boot Server URL in Settings (e.g. https://your-server or http://192.168.1.x:8080).');
  }

  const res = await fetch(url);
  if (!res.ok) {
    throw new Error(`Health check failed (${res.status})`);
  }
  return res.json();
}

export async function sendChatMessage({ model, messages, systemPrompt }) {
  const url = getApiUrl('/api/chat');
  if (isNativePlatform() && url.startsWith('/api/')) {
    throw new Error('Set your PC Spring Boot Server URL in Settings first.');
  }

  const res = await fetch(url, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ model, messages, systemPrompt }),
  });

  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    throw new Error(data.error || `Backend error (${res.status})`);
  }
  return data;
}
