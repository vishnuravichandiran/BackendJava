let audioCtx = null;

function getAudioContext() {
  if (typeof window === 'undefined') return null;
  const AudioCtx = window.AudioContext || window.webkitAudioContext;
  if (!AudioCtx) return null;
  if (!audioCtx) {
    audioCtx = new AudioCtx();
  }
  if (audioCtx.state === 'suspended') {
    audioCtx.resume().catch(() => {});
  }
  return audioCtx;
}

function playTone({ freq, startOffset, duration, gainPeak = 0.08, type = 'sine' }) {
  const ctx = getAudioContext();
  if (!ctx) return;

  const now = ctx.currentTime + startOffset;
  const osc = ctx.createOscillator();
  const gain = ctx.createGain();

  osc.type = type;
  osc.frequency.setValueAtTime(freq, now);

  gain.gain.setValueAtTime(0.0001, now);
  gain.gain.exponentialRampToValueAtTime(gainPeak, now + 0.02);
  gain.gain.exponentialRampToValueAtTime(0.0001, now + duration);

  osc.connect(gain);
  gain.connect(ctx.destination);

  osc.start(now);
  osc.stop(now + duration + 0.02);
}

/**
 * Rising two-note Google-Assistant-style chime when "Jarvis" is detected.
 */
export function playWakeChime() {
  playTone({ freq: 523.25, startOffset: 0, duration: 0.14, gainPeak: 0.08 }); // C5
  playTone({ freq: 659.25, startOffset: 0.09, duration: 0.22, gainPeak: 0.09 }); // E5
  playTone({ freq: 783.99, startOffset: 0.18, duration: 0.26, gainPeak: 0.06 }); // G5
}

/**
 * Subtle confirmation chime when a spoken command is captured.
 */
export function playCaptureChime() {
  playTone({ freq: 783.99, startOffset: 0, duration: 0.12, gainPeak: 0.06 });
  playTone({ freq: 1046.5, startOffset: 0.07, duration: 0.18, gainPeak: 0.05 });
}

/**
 * Soft falling tone when Jarvis goes back to standby.
 */
export function playStandbyChime() {
  playTone({ freq: 587.33, startOffset: 0, duration: 0.14, gainPeak: 0.045 });
  playTone({ freq: 440, startOffset: 0.09, duration: 0.2, gainPeak: 0.04 });
}
