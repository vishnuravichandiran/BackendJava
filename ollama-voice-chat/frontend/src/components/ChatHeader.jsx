import { AudioLines, Menu, Radio, RefreshCw, Volume2, VolumeX } from 'lucide-react';

export default function ChatHeader({
  health,
  onRefreshHealth,
  autoSpeak,
  onToggleAutoSpeak,
  wakeEnabled,
  wakeArmed,
  wakeSupported,
  onToggleWake,
  onOpenVoiceMode,
  onOpenMenu,
}) {
  const statusClass = health.loading ? '' : health.connected ? 'online' : 'offline';
  const statusLabel = health.loading
    ? 'Checking Ollama...'
    : health.connected
      ? `Ollama Connected • ${health.activeModel}`
      : 'Ollama Offline';

  return (
    <header className="chat-header">
      <div className="header-left">
        <button
          type="button"
          className="mobile-menu-btn"
          onClick={onOpenMenu}
          aria-label="Open menu"
        >
          <Menu size={18} />
        </button>

        <div className={`status-pill ${statusClass}`} title={health.error || statusLabel}>
          <span className="status-dot" />
          <span className="status-text">{statusLabel}</span>
        </div>

        <button
          type="button"
          className="icon-pill-btn hide-mobile"
          onClick={onRefreshHealth}
          title="Recheck Ollama connection"
        >
          <RefreshCw size={13} />
        </button>
      </div>

      <div className="header-actions">
        <button
          type="button"
          className={`icon-pill-btn wake-pill-btn ${wakeEnabled ? 'wake-active' : ''}`}
          onClick={onToggleWake}
          disabled={!wakeSupported}
          title={
            !wakeSupported
              ? 'Wake word requires Chrome or Edge'
              : wakeEnabled
                ? 'Listening for "Jarvis" — click to turn off'
                : 'Enable hands-free "Jarvis" wake word'
          }
        >
          <span className={`wake-dot ${wakeArmed ? 'armed' : ''}`} />
          <Radio size={14} />
          <span className="hide-mobile">
            {wakeEnabled ? (wakeArmed ? '"Jarvis" Active' : 'Jarvis Standby') : 'Wake: Jarvis'}
          </span>
        </button>

        <button
          type="button"
          className={`icon-pill-btn ${autoSpeak ? 'active' : ''}`}
          onClick={onToggleAutoSpeak}
          title="Automatically read replies aloud"
        >
          {autoSpeak ? <Volume2 size={14} /> : <VolumeX size={14} />}
          <span className="hide-mobile">{autoSpeak ? 'Auto-speak On' : 'Auto-speak Off'}</span>
        </button>

        <button
          type="button"
          className="icon-pill-btn voice-mode-btn"
          onClick={onOpenVoiceMode}
          title="Launch hands-free voice assistant"
        >
          <AudioLines size={15} />
          <span className="hide-small">Voice Mode</span>
        </button>
      </div>
    </header>
  );
}
