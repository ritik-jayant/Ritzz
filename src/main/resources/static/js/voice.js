/**
 * voice.js - Voice interaction features for Ritzz
 *
 * Uses the Web Speech API (browser built-in) for:
 * 1. SpeechRecognition  → Convert student's spoken answer to text
 * 2. SpeechSynthesis    → Read AI questions and feedback aloud
 *
 * These APIs work in modern Chrome, Edge, and Safari.
 */

// ============================================================
// SPEECH RECOGNITION (Mic → Text)
// ============================================================

let recognition = null;    // SpeechRecognition instance
let isListening = false;   // Current state of microphone

/**
 * Check if the browser supports speech recognition.
 */
function isSpeechRecognitionSupported() {
  return 'webkitSpeechRecognition' in window || 'SpeechRecognition' in window;
}

/**
 * Initialize speech recognition.
 * Called once when the dashboard loads.
 *
 * @param {Function} onResult - Callback with transcribed text when recognition completes
 * @param {Function} onStart  - Callback when recording starts
 * @param {Function} onStop   - Callback when recording stops
 */
function initSpeechRecognition(onResult, onStart, onStop) {
  if (!isSpeechRecognitionSupported()) {
    console.warn('Speech Recognition not supported in this browser.');
    return;
  }

  // Create recognition instance
  const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
  recognition = new SpeechRecognition();

  // Settings
  recognition.lang = 'en-US';        // Language for recognition
  recognition.interimResults = false; // Only final results (not partial)
  recognition.maxAlternatives = 1;   // One transcript result is enough


  // Called when recognition successfully transcribes speech
  recognition.onresult = (event) => {
    const transcript = event.results[0][0].transcript;
    console.log('Transcribed:', transcript);
    if (onResult) onResult(transcript);
  };

  // Called when recognition starts listening
  recognition.onstart = () => {
    isListening = true;
    if (onStart) onStart();
    console.log('Mic: Started listening...');
  };

  // Called when recognition stops (either done or error)
  recognition.onend = () => {
    isListening = false;
    if (onStop) onStop();
    console.log('Mic: Stopped listening.');
  };

  // Handle errors
  recognition.onerror = (event) => {
    isListening = false;
    if (onStop) onStop();
    console.error('Speech recognition error:', event.error);

    if (event.error === 'not-allowed') {
      alert('Microphone access denied. Please allow microphone access in your browser settings.');
    }
  };
}

/**
 * Start listening via microphone.
 */
function startListening() {
	
	stopSpeaking();
	
  if (!recognition) {
    alert('Speech recognition is not supported in this browser. Please use Chrome.');
    return;
  }
  if (!isListening) {
    recognition.start();
  }
}

/**
 * Stop listening via microphone.
 */
function stopListening() {
  if (recognition && isListening) {
    recognition.stop();
  }
}

/**
 * Toggle microphone on/off.
 */
function toggleMic() {
  if (isListening) {
    stopListening();
  } else {
    startListening();
  }
}

// ============================================================
// SPEECH SYNTHESIS (Text → Voice)
// ============================================================

let isSpeaking = false;

/**
 * Check if the browser supports speech synthesis.
 */
function isSpeechSynthesisSupported() {
  return 'speechSynthesis' in window;
}

/**
 * Read text aloud using the browser's text-to-speech.
 *
 * @param {string} text       - The text to speak
 * @param {Function} onEnd    - Callback when speech finishes
 */
function speakText(text, onEnd) {
  if (!isSpeechSynthesisSupported()) {
    console.warn('Speech Synthesis not supported.');
    if (onEnd) onEnd();
    return;
  }

  // Cancel any currently playing speech
  window.speechSynthesis.cancel();

  // Create a new speech utterance
  const utterance = new SpeechSynthesisUtterance(text);
  utterance.lang = 'en-US';
  utterance.rate = 1.3;   // Slightly slower than default for clarity
  utterance.pitch = 1.3;
  utterance.volume = 1.0;

  // Try to use a natural-sounding voice
  const voices = window.speechSynthesis.getVoices();
  const preferredVoice = voices.find(v =>
    v.name.includes('Google') || v.name.includes('Natural') || v.name.includes('David')
  );
  if (preferredVoice) utterance.voice = preferredVoice;

  // Callbacks
  utterance.onstart = () => { isSpeaking = true; };
  utterance.onend = () => {
    isSpeaking = false;
    if (onEnd) onEnd();
  };
  utterance.onerror = () => {
    isSpeaking = false;
    if (onEnd) onEnd();
  };

  window.speechSynthesis.speak(utterance);
}

/**
 * Stop any currently playing speech immediately.
 */
function stopSpeaking() {
  if (isSpeechSynthesisSupported()) {
    window.speechSynthesis.cancel();
    isSpeaking = false;
  }
}

// Preload voices (Chrome requires this)
if (isSpeechSynthesisSupported()) {
  window.speechSynthesis.getVoices();
  window.speechSynthesis.onvoiceschanged = () => {
    window.speechSynthesis.getVoices(); // Reload on change
  };
}