import { useState } from 'react';
import { CheckCircle2, Globe, ShieldCheck, X, XCircle } from 'lucide-react';
import { checkHealth, getBackendBaseUrl, isNativePlatform, setBackendBaseUrl } from '../services/chatApi.js';

export default function SettingsModal({ isOpen, onClose, onSaved }) {
  const [serverUrl, setServerUrl] = useState(() => getBackendBaseUrl());
  const [testing, setTesting] = useState(false);
  const [testResult, setTestResult] = useState(null);
  const [showPrivacy, setShowPrivacy] = useState(false);

  if (!isOpen) return null;

  const native = isNativePlatform();

  const handleTest = async () => {
    setTesting(true);
    setTestResult(null);
    try {
      const data = await checkHealth(serverUrl);
      if (data.connected) {
        setTestResult({
          ok: true,
          message: `Connected! Found models: ${(data.models || []).join(', ') || 'none'}`,
        });
      } else {
        setTestResult({
          ok: false,
          message: data.error || 'Reached Spring Boot, but Ollama is offline.',
        });
      }
    } catch (err) {
      setTestResult({
        ok: false,
        message: err.message || 'Could not reach server URL.',
      });
    } finally {
      setTesting(false);
    }
  };

  const handleSave = () => {
    const saved = setBackendBaseUrl(serverUrl);
    onSaved?.(saved);
    onClose();
  };

  return (
    <div className="settings-overlay" role="dialog" aria-modal="true" aria-label="App Settings">
      <div className="settings-card">
        <div className="settings-header">
          <div className="settings-title-wrap">
            {showPrivacy ? <ShieldCheck size={18} /> : <Globe size={18} />}
            <h2>{showPrivacy ? 'Privacy Policy' : 'Server & Privacy Settings'}</h2>
          </div>
          <button type="button" className="settings-close-btn" onClick={onClose} aria-label="Close">
            <X size={18} />
          </button>
        </div>

        {showPrivacy ? (
          <div className="privacy-content">
            <p>
              <strong>JARVIS Voice Assistant</strong> connects directly to your own self-hosted
              Java Spring Boot + Ollama server.
            </p>
            <ul>
              <li>
                <strong>Microphone Audio:</strong> Only accessed after you tap the mic button,
                Voice Mode, or enable Wake Word. Audio is processed by your device&apos;s built-in
                speech recognition service and never uploaded to our servers.
              </li>
              <li>
                <strong>Chat Messages:</strong> Stored locally on your device
                (<code>localStorage</code>) and sent only to the backend Server URL you configure.
              </li>
              <li>
                <strong>No Ads or Tracking:</strong> This app contains zero analytics SDKs, zero
                ads, and does not sell or share personal data with third parties.
              </li>
              <li>
                <strong>Background Recording:</strong> The app does not silently record audio in
                the background when closed or minimized.
              </li>
            </ul>
            <button
              type="button"
              className="settings-btn secondary"
              onClick={() => setShowPrivacy(false)}
            >
              Back to Settings
            </button>
          </div>
        ) : (
          <div className="settings-body">
            <div className="control-group">
              <label className="control-label" htmlFor="server-url-input">
                <span>Backend Server URL (Spring Boot)</span>
              </label>
              <input
                id="server-url-input"
                type="url"
                className="settings-input"
                placeholder={native ? 'https://your-server.com or http://192.168.1.10:8080' : 'Leave blank for local Vite proxy (/api)'}
                value={serverUrl}
                onChange={(e) => setServerUrl(e.target.value)}
              />
              <span className="settings-help">
                {native
                  ? 'On Android, enter your HTTPS server URL (required for Google Play) or your PC Wi-Fi IP for local debug builds.'
                  : 'Leave empty on desktop to use the built-in Vite proxy to localhost:8080.'}
              </span>
            </div>

            {testResult && (
              <div className={`settings-test-result ${testResult.ok ? 'ok' : 'err'}`}>
                {testResult.ok ? <CheckCircle2 size={15} /> : <XCircle size={15} />}
                <span>{testResult.message}</span>
              </div>
            )}

            <div className="settings-actions">
              <button
                type="button"
                className="settings-btn secondary"
                onClick={handleTest}
                disabled={testing}
              >
                {testing ? 'Testing...' : 'Test Connection'}
              </button>
              <button type="button" className="settings-btn primary" onClick={handleSave}>
                Save URL
              </button>
            </div>

            <div className="settings-divider" />

            <button
              type="button"
              className="privacy-link-btn"
              onClick={() => setShowPrivacy(true)}
            >
              <ShieldCheck size={15} />
              <span>View Privacy Policy &amp; Data Disclosure</span>
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
