import { useCallback, useEffect, useRef, useState } from 'react';
import Sidebar from './components/Sidebar.jsx';
import ChatHeader from './components/ChatHeader.jsx';
import MessageList from './components/MessageList.jsx';
import ChatInput from './components/ChatInput.jsx';
import VoiceOrbModal from './components/VoiceOrbModal.jsx';
import SettingsModal from './components/SettingsModal.jsx';
import { useVoiceAssistant } from './hooks/useVoiceAssistant.js';
import { useWakeWord } from './hooks/useWakeWord.js';
import { checkHealth, sendChatMessage } from './services/chatApi.js';
import { playCaptureChime, playStandbyChime, playWakeChime } from './utils/chime.js';

const STORAGE_KEY = 'ollama_voice_conversations_v1';
const DEFAULT_MODEL = 'llama3.2:latest';

function createConversation() {
  return {
    id: crypto.randomUUID(),
    title: 'New Chat',
    messages: [],
    createdAt: Date.now(),
  };
}

function loadConversations() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      if (Array.isArray(parsed) && parsed.length > 0) return parsed;
    }
  } catch {
    // Ignore storage errors
  }
  return [createConversation()];
}

export default function App() {
  const initialConversationsRef = useRef(null);
  if (!initialConversationsRef.current) {
    initialConversationsRef.current = loadConversations();
  }
  const [conversations, setConversations] = useState(initialConversationsRef.current);
  const [activeId, setActiveId] = useState(initialConversationsRef.current[0].id);
  const [input, setInput] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [autoSpeak, setAutoSpeak] = useState(true);
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [settingsOpen, setSettingsOpen] = useState(false);
  const [voiceModalOpen, setVoiceModalOpen] = useState(false);
  const [isJarvisMode, setIsJarvisMode] = useState(false);
  const [wakeEnabled, setWakeEnabled] = useState(false);
  const [voiceTranscript, setVoiceTranscript] = useState('');
  const [voiceReplyPreview, setVoiceReplyPreview] = useState('');

  const [selectedModel, setSelectedModel] = useState(DEFAULT_MODEL);
  const [health, setHealth] = useState({
    loading: true,
    connected: false,
    models: [],
    activeModel: DEFAULT_MODEL,
    error: null,
  });

  const voice = useVoiceAssistant();
  const voiceModalOpenRef = useRef(false);
  const isJarvisModeRef = useRef(false);
  const wakeEnabledRef = useRef(false);
  voiceModalOpenRef.current = voiceModalOpen;
  isJarvisModeRef.current = isJarvisMode;
  wakeEnabledRef.current = wakeEnabled;

  const activeConversation =
    conversations.find((c) => c.id === activeId) || conversations[0];

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(conversations));
    } catch {
      // Ignore quota errors
    }
  }, [conversations]);

  const refreshHealth = useCallback(async () => {
    setHealth((prev) => ({ ...prev, loading: true }));
    try {
      const data = await checkHealth();
      const models = Array.isArray(data.models) ? data.models : [];
      const fallbackModel = models.includes(DEFAULT_MODEL)
        ? DEFAULT_MODEL
        : models[0] || data.defaultModel || DEFAULT_MODEL;
      setSelectedModel((curr) => (models.length === 0 || models.includes(curr) ? curr : fallbackModel));
      setHealth({
        loading: false,
        connected: Boolean(data.connected),
        models,
        activeModel: fallbackModel,
        error: data.error || null,
      });
    } catch (err) {
      setHealth({
        loading: false,
        connected: false,
        models: [],
        activeModel: selectedModel,
        error: 'Spring Boot backend is not reachable on port 8080.',
      });
    }
  }, [selectedModel]);

  useEffect(() => {
    refreshHealth();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const updateActiveMessages = useCallback(
    (updater, titleCandidate) => {
      setConversations((prev) =>
        prev.map((conv) => {
          if (conv.id !== activeId) return conv;
          const nextMessages = updater(conv.messages);
          const nextTitle =
            conv.title === 'New Chat' && titleCandidate
              ? titleCandidate.slice(0, 38) + (titleCandidate.length > 38 ? '…' : '')
              : conv.title;
          return { ...conv, title: nextTitle, messages: nextMessages };
        })
      );
    },
    [activeId]
  );

  const sendPrompt = useCallback(
    async (text, { fromVoiceModal = false, asJarvis = false } = {}) => {
      const trimmed = (text ?? '').trim();
      if (!trimmed || isLoading) return;

      const userMsg = {
        id: crypto.randomUUID(),
        role: 'user',
        content: trimmed,
      };

      const history = (activeConversation?.messages || [])
        .filter((m) => !m.isError)
        .map((m) => ({ role: m.role, content: m.content }));
      history.push({ role: 'user', content: trimmed });

      setInput('');
      setVoiceTranscript(trimmed);
      updateActiveMessages((msgs) => [...msgs, userMsg], trimmed);
      setIsLoading(true);

      try {
        const systemPrompt = asJarvis
          ? 'You are JARVIS, a sharp, warm, and helpful voice assistant powered by Llama 3.2 running locally. Respond like Google Assistant: concise, natural, conversational, directly answering in 1 to 3 clear sentences without markdown symbols unless code is explicitly requested.'
          : fromVoiceModal
            ? 'You are a helpful, friendly voice assistant powered by Llama 3.2. Keep responses concise, natural, and conversational.'
            : 'You are a helpful AI assistant powered by Llama 3.2 running locally via Ollama.';

        const data = await sendChatMessage({
          model: selectedModel,
          messages: history,
          systemPrompt,
        });

        const assistantMsg = {
          id: crypto.randomUUID(),
          role: 'assistant',
          content: data.reply,
          durationMs: data.durationMs,
        };

        updateActiveMessages((msgs) => [...msgs, assistantMsg]);
        setVoiceReplyPreview(data.reply);

        if (fromVoiceModal || asJarvis || autoSpeak) {
          voice.speak(data.reply, {
            messageId: assistantMsg.id,
            onEnd: () => {
              // After JARVIS finishes speaking, return cleanly to passive wake-word standby
              if (asJarvis && wakeEnabledRef.current && voiceModalOpenRef.current) {
                playStandbyChime();
                setVoiceModalOpen(false);
                setIsJarvisMode(false);
              }
            },
          });
        }
      } catch (err) {
        const errorMsg = {
          id: crypto.randomUUID(),
          role: 'assistant',
          content: err.message || 'Something went wrong while contacting Ollama.',
          isError: true,
        };
        updateActiveMessages((msgs) => [...msgs, errorMsg]);
        setVoiceReplyPreview(errorMsg.content);
        if (asJarvis) {
          voice.speak('Sorry, I could not reach your local Ollama model right now.');
        }
      } finally {
        setIsLoading(false);
      }
    },
    [activeConversation, autoSpeak, isLoading, selectedModel, updateActiveMessages, voice]
  );

  const handleNewChat = () => {
    voice.stopSpeaking();
    voice.stopListening();
    const fresh = createConversation();
    setConversations((prev) => [fresh, ...prev]);
    setActiveId(fresh.id);
    setSidebarOpen(false);
  };

  const handleDeleteChat = (id) => {
    setConversations((prev) => {
      const remaining = prev.filter((c) => c.id !== id);
      if (remaining.length === 0) {
        const fresh = createConversation();
        setActiveId(fresh.id);
        return [fresh];
      }
      if (id === activeId) {
        setActiveId(remaining[0].id);
      }
      return remaining;
    });
  };

  const handleToggleMic = () => {
    if (voice.isListening) {
      voice.stopListening();
      return;
    }
    voice.startListening({
      onInterim: (preview) => setInput(preview),
      onFinal: (finalText) => {
        setInput('');
        sendPrompt(finalText, { fromVoiceModal: false });
      },
    });
  };

  const startVoiceModalListen = useCallback(
    ({ asJarvis = false } = {}) => {
      setVoiceTranscript('');
      setVoiceReplyPreview('');
      voice.startListening({
        onInterim: (preview) => setVoiceTranscript(preview),
        onFinal: (finalText) => {
          if (voiceModalOpenRef.current) {
            if (asJarvis || isJarvisModeRef.current) {
              playCaptureChime();
            }
            sendPrompt(finalText, {
              fromVoiceModal: true,
              asJarvis: asJarvis || isJarvisModeRef.current,
            });
          }
        },
      });
    },
    [sendPrompt, voice]
  );

  const handleWake = useCallback(
    ({ command }) => {
      playWakeChime();
      setIsJarvisMode(true);
      setVoiceModalOpen(true);
      setVoiceReplyPreview('');

      if (command && command.length >= 2) {
        // One-shot command: e.g. "Jarvis, what is Java?"
        setVoiceTranscript(command);
        sendPrompt(command, { fromVoiceModal: true, asJarvis: true });
      } else {
        // Bare wake word: "Jarvis" -> greet briefly and immediately listen
        setVoiceTranscript('');
        voice.speak('Yes?', {
          onEnd: () => {
            if (voiceModalOpenRef.current) {
              startVoiceModalListen({ asJarvis: true });
            }
          },
        });
      }
    },
    [sendPrompt, startVoiceModalListen, voice]
  );

  const wake = useWakeWord({
    enabled: wakeEnabled,
    paused: voiceModalOpen || voice.isListening || voice.isSpeaking || isLoading,
    onWake: handleWake,
  });

  const handleToggleWake = () => {
    wake.setWakeError('');
    if (!wakeEnabled) {
      playWakeChime();
      setAutoSpeak(true);
      setWakeEnabled(true);
    } else {
      playStandbyChime();
      setWakeEnabled(false);
    }
  };

  const handleOpenVoiceMode = () => {
    setIsJarvisMode(false);
    setVoiceModalOpen(true);
    setVoiceReplyPreview('');
    setVoiceTranscript('');
    if (voice.speechSupported) {
      setTimeout(() => startVoiceModalListen({ asJarvis: false }), 120);
    }
  };

  const handleCloseVoiceMode = () => {
    voice.stopListening();
    voice.stopSpeaking();
    setVoiceModalOpen(false);
    setIsJarvisMode(false);
  };

  const voiceOrbMode = voice.isListening
    ? 'listening'
    : isLoading
      ? 'thinking'
      : voice.isSpeaking
        ? 'speaking'
        : 'idle';

  return (
    <div className="app-shell">
      <Sidebar
        conversations={conversations}
        activeId={activeConversation.id}
        onSelect={setActiveId}
        onNewChat={handleNewChat}
        onDelete={handleDeleteChat}
        models={health.models}
        selectedModel={selectedModel}
        onSelectModel={setSelectedModel}
        voices={voice.voices}
        selectedVoiceURI={voice.selectedVoiceURI}
        onSelectVoice={voice.setSelectedVoiceURI}
        speechRate={voice.speechRate}
        onChangeRate={voice.setSpeechRate}
        onOpenSettings={() => setSettingsOpen(true)}
        isOpen={sidebarOpen}
        onClose={() => setSidebarOpen(false)}
      />

      <main className="main-area">
        <ChatHeader
          health={{ ...health, activeModel: selectedModel }}
          onRefreshHealth={refreshHealth}
          autoSpeak={autoSpeak}
          onToggleAutoSpeak={() => {
            if (autoSpeak) voice.stopSpeaking();
            setAutoSpeak((v) => !v);
          }}
          wakeEnabled={wakeEnabled}
          wakeArmed={wake.isArmed}
          wakeSupported={wake.supported}
          onToggleWake={handleToggleWake}
          onOpenVoiceMode={handleOpenVoiceMode}
          onOpenMenu={() => setSidebarOpen(true)}
        />

        <MessageList
          messages={activeConversation.messages}
          isLoading={isLoading}
          speakingMessageId={voice.speakingMessageId}
          onSpeak={(msg) => voice.speak(msg.content, { messageId: msg.id })}
          onStopSpeak={voice.stopSpeaking}
          onPickPrompt={(prompt) => sendPrompt(prompt)}
        />

        <ChatInput
          value={input}
          onChange={setInput}
          onSend={() => sendPrompt(input)}
          isLoading={isLoading}
          isListening={voice.isListening}
          isSpeaking={voice.isSpeaking}
          interimTranscript={voice.interimTranscript}
          speechSupported={voice.speechSupported}
          voiceError={wake.wakeError || voice.voiceError}
          onToggleMic={handleToggleMic}
          onStopSpeak={voice.stopSpeaking}
        />
      </main>

      <VoiceOrbModal
        isOpen={voiceModalOpen}
        mode={voiceOrbMode}
        isJarvis={isJarvisMode}
        wakeEnabled={wakeEnabled}
        transcript={voiceTranscript}
        replyPreview={voiceReplyPreview}
        speechSupported={voice.speechSupported}
        voiceError={voice.voiceError}
        onStartListen={() => startVoiceModalListen({ asJarvis: isJarvisMode })}
        onStopListen={voice.stopListening}
        onStopSpeak={voice.stopSpeaking}
        onClose={handleCloseVoiceMode}
      />

      <SettingsModal
        isOpen={settingsOpen}
        onClose={() => setSettingsOpen(false)}
        onSaved={() => refreshHealth()}
      />
    </div>
  );
}
