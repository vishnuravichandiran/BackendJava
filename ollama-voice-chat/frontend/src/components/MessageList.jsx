import { useEffect, useRef } from 'react';
import { AudioLines, Sparkles } from 'lucide-react';
import MessageBubble from './MessageBubble.jsx';

const STARTER_PROMPTS = [
  {
    title: 'Explain Core Java OOP',
    desc: 'Quick breakdown of the 4 pillars with examples',
    prompt: 'Explain the 4 pillars of OOP in Java with a short code example.',
  },
  {
    title: 'Spring Boot REST API',
    desc: 'How controllers, services, and DTOs fit together',
    prompt: 'How do Spring Boot controllers, services, and DTOs work together?',
  },
  {
    title: 'Voice Assistant Greeting',
    desc: 'Short conversational reply great for speech',
    prompt: 'Introduce yourself in two friendly sentences as my local Llama 3.2 voice assistant.',
  },
  {
    title: 'Debug Like a Pro',
    desc: 'Common mistakes in Java collections',
    prompt: 'What are the 5 most common mistakes beginners make with Java ArrayList and HashMap?',
  },
];

export default function MessageList({
  messages,
  isLoading,
  speakingMessageId,
  onSpeak,
  onStopSpeak,
  onPickPrompt,
}) {
  const bottomRef = useRef(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, isLoading]);

  return (
    <div className="messages-scroll">
      <div className="messages-inner">
        {messages.length === 0 && !isLoading ? (
          <div className="welcome-state">
            <div className="welcome-orb">
              <AudioLines size={34} color="#fff" />
            </div>
            <h1 className="welcome-title">Talk to Llama 3.2 Locally</h1>
            <p className="welcome-subtitle">
              Powered by your local Ollama model through a Java Spring Boot backend. Enable{' '}
              <strong>Wake: Jarvis</strong> in the header and just say{' '}
              <strong>"Jarvis"</strong> anytime, click the mic, or launch Voice Mode.
            </p>
            <div className="prompt-grid">
              {STARTER_PROMPTS.map((item) => (
                <button
                  key={item.title}
                  type="button"
                  className="prompt-card"
                  onClick={() => onPickPrompt(item.prompt)}
                >
                  <span className="prompt-card-title">{item.title}</span>
                  <span className="prompt-card-desc">{item.desc}</span>
                </button>
              ))}
            </div>
          </div>
        ) : (
          <>
            {messages.map((msg) => (
              <MessageBubble
                key={msg.id}
                message={msg}
                isSpeaking={speakingMessageId === msg.id}
                onSpeak={onSpeak}
                onStopSpeak={onStopSpeak}
              />
            ))}

            {isLoading && (
              <div className="message-row assistant">
                <div className="avatar assistant">
                  <Sparkles size={16} />
                </div>
                <div className="bubble-wrap">
                  <div className="bubble">
                    <div className="typing-dots" aria-label="Llama 3.2 is thinking">
                      <span />
                      <span />
                      <span />
                    </div>
                  </div>
                </div>
              </div>
            )}
          </>
        )}
        <div ref={bottomRef} />
      </div>
    </div>
  );
}
