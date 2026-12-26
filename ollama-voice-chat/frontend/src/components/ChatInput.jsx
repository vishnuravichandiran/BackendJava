import { useEffect, useRef } from 'react';
import { Mic, MicOff, Send, Square } from 'lucide-react';

export default function ChatInput({
  value,
  onChange,
  onSend,
  isLoading,
  isListening,
  isSpeaking,
  interimTranscript,
  speechSupported,
  voiceError,
  onToggleMic,
  onStopSpeak,
}) {
  const textareaRef = useRef(null);

  useEffect(() => {
    const el = textareaRef.current;
    if (!el) return;
    el.style.height = 'auto';
    el.style.height = `${Math.min(el.scrollHeight, 150)}px`;
  }, [value]);

  const handleKeyDown = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      if (!isLoading && value.trim()) {
        onSend();
      }
    }
  };

  return (
    <div className="composer-area">
      <div className="composer-inner">
        {isListening && (
          <div className="interim-banner">
            <Mic size={14} />
            <span>{interimTranscript || 'Listening... speak your question now'}</span>
          </div>
        )}

        {voiceError && <div className="voice-error-toast">{voiceError}</div>}

        <div className="composer-box">
          <button
            type="button"
            className={`composer-btn ${isListening ? 'mic-active' : ''}`}
            onClick={onToggleMic}
            disabled={!speechSupported || isLoading}
            title={
              !speechSupported
                ? 'Speech recognition requires Chrome or Edge'
                : isListening
                  ? 'Stop listening'
                  : 'Speak your question'
            }
            aria-label="Toggle microphone"
          >
            {isListening ? <MicOff size={18} /> : <Mic size={18} />}
          </button>

          <textarea
            ref={textareaRef}
            className="composer-textarea"
            rows={1}
            placeholder="Ask Llama 3.2 anything, or tap the mic..."
            value={value}
            onChange={(e) => onChange(e.target.value)}
            onKeyDown={handleKeyDown}
            disabled={isLoading}
          />

          {isSpeaking && (
            <button
              type="button"
              className="composer-btn"
              onClick={onStopSpeak}
              title="Stop speaking"
              aria-label="Stop speaking"
            >
              <Square size={15} />
            </button>
          )}

          <button
            type="button"
            className="composer-btn send-btn"
            onClick={onSend}
            disabled={isLoading || !value.trim()}
            title="Send message"
            aria-label="Send message"
          >
            <Send size={17} />
          </button>
        </div>

        <div className="composer-hint">
          Enter to send • Shift+Enter for new line • Toggle "Wake: Jarvis" for hands-free voice
        </div>
      </div>
    </div>
  );
}
