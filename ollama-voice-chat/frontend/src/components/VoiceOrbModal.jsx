import { AudioLines, Mic, MicOff, Radio, Sparkles, Square, X } from 'lucide-react';

export default function VoiceOrbModal({
  isOpen,
  mode, // 'idle' | 'listening' | 'thinking' | 'speaking'
  isJarvis,
  wakeEnabled,
  transcript,
  replyPreview,
  speechSupported,
  voiceError,
  onStartListen,
  onStopListen,
  onStopSpeak,
  onClose,
}) {
  if (!isOpen) return null;

  const stateLabels = isJarvis
    ? {
        idle: 'Say "Jarvis" or tap to speak',
        listening: "Yes, I'm listening...",
        thinking: 'JARVIS is thinking...',
        speaking: 'JARVIS is speaking...',
      }
    : {
        idle: 'Tap the orb to speak',
        listening: 'Listening...',
        thinking: 'Llama 3.2 is thinking...',
        speaking: 'Speaking...',
      };

  const handleOrbClick = () => {
    if (mode === 'listening') {
      onStopListen();
    } else if (mode === 'speaking') {
      onStopSpeak();
      onStartListen();
    } else if (mode === 'idle') {
      onStartListen();
    }
  };

  return (
    <div
      className={`voice-modal-overlay ${isJarvis ? 'jarvis-theme' : ''}`}
      role="dialog"
      aria-modal="true"
      aria-label={isJarvis ? 'JARVIS Voice Assistant' : 'Voice Assistant'}
    >
      <button type="button" className="voice-modal-close" onClick={onClose} aria-label="Close voice mode">
        <X size={20} />
      </button>

      {isJarvis && (
        <div className="jarvis-badge">
          <Radio size={13} />
          <span>J.A.R.V.I.S • Hands-Free Mode</span>
        </div>
      )}

      <div className={`voice-orb-stage ${mode} ${isJarvis ? 'jarvis' : ''}`}>
        <div className="orb-ring" />
        <div className="orb-ring delay" />
        <button
          type="button"
          className="voice-orb-core"
          onClick={handleOrbClick}
          disabled={!speechSupported || mode === 'thinking'}
          aria-label="Voice assistant orb"
        >
          {mode === 'listening' && <Mic size={46} />}
          {mode === 'thinking' && <Sparkles size={44} />}
          {mode === 'speaking' && <AudioLines size={48} />}
          {mode === 'idle' && <Mic size={44} />}
        </button>
      </div>

      {/* Google-Assistant-style animated equalizer dots */}
      <div className={`google-dots ${mode}`} aria-hidden="true">
        <span />
        <span />
        <span />
        <span />
      </div>

      <div className="voice-state-label">{stateLabels[mode] || 'Ready'}</div>

      <div className="voice-transcript-box">
        {mode === 'listening' && (transcript || 'Go ahead, I am listening...')}
        {mode === 'thinking' && (transcript ? `"${transcript}"` : 'Sending your question to Ollama...')}
        {mode === 'speaking' && replyPreview}
        {mode === 'idle' &&
          (voiceError ||
            (speechSupported
              ? 'Ask a question out loud — I will query your local Llama 3.2 model and speak the answer back.'
              : 'Speech recognition is not supported in this browser. Please open in Chrome or Edge.'))}
      </div>

      <div className="voice-modal-controls">
        {mode === 'listening' ? (
          <button type="button" className="voice-pill-action" onClick={onStopListen}>
            <MicOff size={16} />
            Stop Listening
          </button>
        ) : mode === 'speaking' ? (
          <button type="button" className="voice-pill-action" onClick={onStopSpeak}>
            <Square size={15} />
            Stop Speaking
          </button>
        ) : (
          <button
            type="button"
            className="voice-pill-action primary"
            onClick={onStartListen}
            disabled={!speechSupported || mode === 'thinking'}
          >
            <Mic size={16} />
            Speak Now
          </button>
        )}

        <button type="button" className="voice-pill-action" onClick={onClose}>
          {wakeEnabled ? 'Back to Standby' : 'Back to Chat'}
        </button>
      </div>
    </div>
  );
}
