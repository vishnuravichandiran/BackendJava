import { MessageSquare, Plus, Settings, Sparkles, Trash2 } from 'lucide-react';

export default function Sidebar({
  conversations,
  activeId,
  onSelect,
  onNewChat,
  onDelete,
  models,
  selectedModel,
  onSelectModel,
  voices,
  selectedVoiceURI,
  onSelectVoice,
  speechRate,
  onChangeRate,
  onOpenSettings,
  isOpen,
  onClose,
}) {
  return (
    <>
      <div className={`sidebar-backdrop ${isOpen ? 'open' : ''}`} onClick={onClose} />
      <aside className={`sidebar ${isOpen ? 'open' : ''}`}>
        <div className="sidebar-brand">
          <div className="brand-mark">
            <Sparkles size={19} />
          </div>
          <div>
            <div className="brand-title">Llama 3.2 Voice</div>
            <div className="brand-subtitle">Local Ollama • Spring Boot</div>
          </div>
        </div>

        <button type="button" className="new-chat-btn" onClick={onNewChat}>
          <Plus size={16} />
          New Chat
        </button>

        <div className="sidebar-section-label">Conversations</div>
        <div className="chat-list">
          {conversations.map((conv) => (
            <button
              key={conv.id}
              type="button"
              className={`chat-item ${conv.id === activeId ? 'active' : ''}`}
              onClick={() => {
                onSelect(conv.id);
                onClose();
              }}
            >
              <MessageSquare size={14} style={{ flexShrink: 0, opacity: 0.7 }} />
              <span className="chat-item-title">{conv.title || 'New Chat'}</span>
              <span
                role="button"
                tabIndex={0}
                className="chat-item-delete"
                title="Delete chat"
                onClick={(e) => {
                  e.stopPropagation();
                  onDelete(conv.id);
                }}
                onKeyDown={(e) => {
                  if (e.key === 'Enter' || e.key === ' ') {
                    e.stopPropagation();
                    onDelete(conv.id);
                  }
                }}
              >
                <Trash2 size={13} />
              </span>
            </button>
          ))}
        </div>

        <div className="sidebar-footer">
          <div className="control-group">
            <label className="control-label" htmlFor="model-select">
              <span>Model</span>
            </label>
            <select
              id="model-select"
              className="control-select"
              value={selectedModel}
              onChange={(e) => onSelectModel(e.target.value)}
            >
              {models.length > 0 ? (
                models.map((m) => (
                  <option key={m} value={m}>
                    {m}
                  </option>
                ))
              ) : (
                <option value={selectedModel}>{selectedModel}</option>
              )}
            </select>
          </div>

          {voices.length > 0 && (
            <div className="control-group">
              <label className="control-label" htmlFor="voice-select">
                <span>Assistant Voice</span>
              </label>
              <select
                id="voice-select"
                className="control-select"
                value={selectedVoiceURI}
                onChange={(e) => onSelectVoice(e.target.value)}
              >
                {voices.map((v) => (
                  <option key={v.voiceURI} value={v.voiceURI}>
                    {v.name} ({v.lang})
                  </option>
                ))}
              </select>
            </div>
          )}

          <div className="control-group">
            <label className="control-label" htmlFor="rate-range">
              <span>Voice Speed</span>
              <span>{speechRate.toFixed(1)}x</span>
            </label>
            <input
              id="rate-range"
              type="range"
              min="0.7"
              max="1.5"
              step="0.1"
              value={speechRate}
              onChange={(e) => onChangeRate(parseFloat(e.target.value))}
              className="control-range"
            />
          </div>

          <button
            type="button"
            className="sidebar-settings-btn"
            onClick={() => {
              onOpenSettings();
              onClose();
            }}
          >
            <Settings size={14} />
            <span>Server &amp; Privacy</span>
          </button>
        </div>
      </aside>
    </>
  );
}
