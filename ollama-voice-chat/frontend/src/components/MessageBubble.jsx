import { useState } from 'react';
import { Check, Copy, Sparkles, Square, User, Volume2 } from 'lucide-react';

function renderInline(text) {
  const parts = text.split(/(`[^`]+`|\*\*[^*]+\*\*|\*[^*]+\*)/g);
  return parts.map((part, idx) => {
    if (part.startsWith('`') && part.endsWith('`') && part.length >= 2) {
      return (
        <code key={idx} className="inline-code">
          {part.slice(1, -1)}
        </code>
      );
    }
    if (part.startsWith('**') && part.endsWith('**') && part.length >= 4) {
      return <strong key={idx}>{part.slice(2, -2)}</strong>;
    }
    if (part.startsWith('*') && part.endsWith('*') && part.length >= 2) {
      return <em key={idx}>{part.slice(1, -1)}</em>;
    }
    return part;
  });
}

function CodeBlock({ language, code }) {
  const [copied, setCopied] = useState(false);

  const handleCopy = () => {
    navigator.clipboard?.writeText(code);
    setCopied(true);
    setTimeout(() => setCopied(false), 1500);
  };

  return (
    <div className="code-block">
      <div className="code-block-header">
        <span>{language || 'code'}</span>
        <button type="button" className="code-copy-btn" onClick={handleCopy}>
          {copied ? <Check size={12} /> : <Copy size={12} />}
          {copied ? 'Copied' : 'Copy'}
        </button>
      </div>
      <pre>
        <code>{code}</code>
      </pre>
    </div>
  );
}

function MarkdownContent({ content }) {
  const segments = content.split(/(```[\s\S]*?```)/g);

  return segments.map((segment, segIdx) => {
    if (segment.startsWith('```') && segment.endsWith('```')) {
      const inner = segment.slice(3, -3);
      const newlineIdx = inner.indexOf('\n');
      const language = newlineIdx >= 0 ? inner.slice(0, newlineIdx).trim() : '';
      const code = newlineIdx >= 0 ? inner.slice(newlineIdx + 1) : inner;
      return <CodeBlock key={segIdx} language={language} code={code.replace(/\n$/, '')} />;
    }

    const lines = segment.split('\n');
    const blocks = [];
    let listItems = [];
    let listType = null;

    const flushList = (key) => {
      if (listItems.length > 0) {
        const Tag = listType === 'ol' ? 'ol' : 'ul';
        blocks.push(
          <Tag key={`list-${key}`}>
            {listItems.map((item, i) => (
              <li key={i}>{renderInline(item)}</li>
            ))}
          </Tag>
        );
        listItems = [];
        listType = null;
      }
    };

    lines.forEach((line, i) => {
      const trimmed = line.trim();
      if (!trimmed) {
        flushList(`${segIdx}-${i}`);
        return;
      }

      const ulMatch = trimmed.match(/^[-*]\s+(.*)/);
      const olMatch = trimmed.match(/^\d+\.\s+(.*)/);
      const headingMatch = trimmed.match(/^(#{1,3})\s+(.*)/);

      if (ulMatch) {
        if (listType && listType !== 'ul') flushList(`${segIdx}-${i}`);
        listType = 'ul';
        listItems.push(ulMatch[1]);
      } else if (olMatch) {
        if (listType && listType !== 'ol') flushList(`${segIdx}-${i}`);
        listType = 'ol';
        listItems.push(olMatch[1]);
      } else if (headingMatch) {
        flushList(`${segIdx}-${i}`);
        const level = headingMatch[1].length;
        const Tag = `h${level}`;
        blocks.push(<Tag key={`h-${segIdx}-${i}`}>{renderInline(headingMatch[2])}</Tag>);
      } else {
        flushList(`${segIdx}-${i}`);
        blocks.push(<p key={`p-${segIdx}-${i}`}>{renderInline(line)}</p>);
      }
    });

    flushList(`${segIdx}-end`);
    return <div key={segIdx}>{blocks}</div>;
  });
}

export default function MessageBubble({ message, isSpeaking, onSpeak, onStopSpeak }) {
  const [copied, setCopied] = useState(false);
  const isUser = message.role === 'user';

  const handleCopy = () => {
    navigator.clipboard?.writeText(message.content);
    setCopied(true);
    setTimeout(() => setCopied(false), 1500);
  };

  return (
    <div className={`message-row ${isUser ? 'user' : 'assistant'} ${message.isError ? 'error' : ''}`}>
      <div className={`avatar ${isUser ? 'user' : 'assistant'}`}>
        {isUser ? <User size={16} /> : <Sparkles size={16} />}
      </div>

      <div className="bubble-wrap">
        <div className="bubble">
          {isUser ? (
            <p style={{ whiteSpace: 'pre-wrap' }}>{message.content}</p>
          ) : (
            <MarkdownContent content={message.content} />
          )}
        </div>

        <div className="bubble-meta">
          {!isUser && !message.isError && (
            <>
              <button
                type="button"
                className={`meta-action ${isSpeaking ? 'speaking' : ''}`}
                onClick={() => (isSpeaking ? onStopSpeak() : onSpeak(message))}
                title={isSpeaking ? 'Stop speaking' : 'Read aloud'}
              >
                {isSpeaking ? <Square size={11} /> : <Volume2 size={12} />}
                {isSpeaking ? 'Stop' : 'Listen'}
              </button>

              <button type="button" className="meta-action" onClick={handleCopy} title="Copy response">
                {copied ? <Check size={11} /> : <Copy size={11} />}
                {copied ? 'Copied' : 'Copy'}
              </button>

              {message.durationMs != null && (
                <span>{(message.durationMs / 1000).toFixed(1)}s</span>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
}
