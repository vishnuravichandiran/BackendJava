import { useCallback, useEffect, useRef, useState } from 'react';

// Matches "jarvis", "hey jarvis", "ok jarvis", plus common speech-recognition variants
const WAKE_REGEX = /\b(?:hey\s+|ok(?:ay)?\s+|hi\s+)?(?:jarvis|jervis|jarves|jarvice)\b[,.:!?]?\s*(.*)/i;

/**
 * Continuous local wake-word listener using the browser's Web Speech API.
 * Automatically restarts on browser silence timeouts and pauses cleanly while
 * active dictation or TTS playback is happening to avoid self-triggering.
 */
export function useWakeWord({ enabled, paused, onWake }) {
  const SpeechRecognition =
    typeof window !== 'undefined'
      ? window.SpeechRecognition || window.webkitSpeechRecognition
      : null;
  const supported = Boolean(SpeechRecognition);

  const [isArmed, setIsArmed] = useState(false);
  const [lastHeard, setLastHeard] = useState('');
  const [wakeError, setWakeError] = useState('');

  const recognitionRef = useRef(null);
  const restartTimerRef = useRef(null);
  const pendingWakeTimerRef = useRef(null);
  const enabledRef = useRef(enabled);
  const pausedRef = useRef(paused);
  const onWakeRef = useRef(onWake);
  const lastTriggerAtRef = useRef(0);
  const isStoppingRef = useRef(false);

  enabledRef.current = enabled;
  pausedRef.current = paused;
  onWakeRef.current = onWake;

  const clearRestartTimer = () => {
    if (restartTimerRef.current) {
      clearTimeout(restartTimerRef.current);
      restartTimerRef.current = null;
    }
  };

  const clearPendingWakeTimer = () => {
    if (pendingWakeTimerRef.current) {
      clearTimeout(pendingWakeTimerRef.current);
      pendingWakeTimerRef.current = null;
    }
  };

  const stopInstance = useCallback(() => {
    clearRestartTimer();
    clearPendingWakeTimer();
    const rec = recognitionRef.current;
    if (rec) {
      isStoppingRef.current = true;
      try {
        rec.onresult = null;
        rec.onend = null;
        rec.onerror = null;
        rec.abort();
      } catch {
        // Ignore stop errors
      }
      recognitionRef.current = null;
    }
    setIsArmed(false);
  }, []);

  const startInstance = useCallback(() => {
    if (!SpeechRecognition || !enabledRef.current || pausedRef.current) return;
    if (recognitionRef.current) return;

    clearRestartTimer();
    isStoppingRef.current = false;

    const recognition = new SpeechRecognition();
    recognition.lang = 'en-US';
    recognition.continuous = true;
    recognition.interimResults = true;
    recognition.maxAlternatives = 1;

    recognition.onstart = () => {
      setIsArmed(true);
      setWakeError('');
    };

    recognition.onresult = (event) => {
      if (!enabledRef.current || pausedRef.current) return;

      let combined = '';
      for (let i = event.resultIndex; i < event.results.length; i++) {
        combined += ' ' + event.results[i][0].transcript;
      }
      const text = combined.trim();
      if (!text) return;
      setLastHeard(text);

      const match = text.match(WAKE_REGEX);
      if (!match) return;

      const now = Date.now();
      if (now - lastTriggerAtRef.current < 1800) return;

      const trailingCommand = (match[1] || '').trim();
      const lastResult = event.results[event.results.length - 1];

      clearPendingWakeTimer();

      const fireWake = (cmd) => {
        if (!enabledRef.current || pausedRef.current) return;
        const ts = Date.now();
        if (ts - lastTriggerAtRef.current < 1800) return;
        lastTriggerAtRef.current = ts;
        stopInstance();
        onWakeRef.current?.({ command: cmd });
      };

      // If speech segment is final, trigger immediately with the full command (or empty for follow-up).
      if (lastResult?.isFinal) {
        fireWake(trailingCommand);
        return;
      }

      // Otherwise wait briefly so one-breath commands like "Jarvis, what is Java?" finish capturing.
      pendingWakeTimerRef.current = setTimeout(() => {
        fireWake(trailingCommand);
      }, trailingCommand ? 950 : 650);
    };

    recognition.onerror = (event) => {
      if (event.error === 'not-allowed' || event.error === 'service-not-allowed') {
        setWakeError('Microphone permission denied. Allow mic access in your browser to use "Jarvis".');
        setIsArmed(false);
        return;
      }
      if (event.error !== 'no-speech' && event.error !== 'aborted') {
        setWakeError(`Wake word error: ${event.error}`);
      }
    };

    recognition.onend = () => {
      recognitionRef.current = null;
      setIsArmed(false);
      if (isStoppingRef.current || !enabledRef.current || pausedRef.current) return;
      restartTimerRef.current = setTimeout(() => {
        startInstance();
      }, 350);
    };

    recognitionRef.current = recognition;
    try {
      recognition.start();
    } catch {
      recognitionRef.current = null;
      setIsArmed(false);
      restartTimerRef.current = setTimeout(() => {
        startInstance();
      }, 700);
    }
  }, [SpeechRecognition, stopInstance]);

  useEffect(() => {
    if (enabled && !paused && supported) {
      const timer = setTimeout(() => {
        startInstance();
      }, 280);
      return () => {
        clearTimeout(timer);
        stopInstance();
      };
    } else {
      stopInstance();
    }
    return undefined;
  }, [enabled, paused, supported, startInstance, stopInstance]);

  useEffect(() => {
    return () => {
      stopInstance();
    };
  }, [stopInstance]);

  return {
    supported,
    isArmed,
    lastHeard,
    wakeError,
    setWakeError,
  };
}
