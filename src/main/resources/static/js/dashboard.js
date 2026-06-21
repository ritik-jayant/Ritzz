/**
 * dashboard.js - Main dashboard controller for Ritzz
 *
 * Handles:
 * - Authentication check
 * - Language and experience selection modals
 * - Interview session flow (start → answer → feedback → next question → stop → report)
 * - Chat UI rendering
 * - Voice input/output integration
 */

// ============================================================
// STATE
// ============================================================
let currentUser = null;
let interviewActive = false;
let currentQuestion = '';
let questionCount = 0;
let conversationHistory = [];

// ============================================================
// INIT
// ============================================================
document.addEventListener('DOMContentLoaded', async () => {
  // 1. Check authentication
  if (!requireAuth()) return;

  // 2. Load user data from localStorage
  currentUser = getStoredUser() || {};

  // 3. Render sidebar
  renderSidebarProfile();

  // 4. Show language/experience modals if not set
  if (!currentUser.language || !currentUser.experience) {
    showLanguageModal();
  }

  // 5. Set up event listeners
  setupEventListeners();
  setupModalListeners();

  // 6. Initialize voice
  initVoice();
});

// ============================================================
// SIDEBAR PROFILE
// ============================================================
function renderSidebarProfile() {
  const initials = (currentUser.fullName || 'U')
    .split(' ')
    .map(n => n[0])
    .join('')
    .toUpperCase()
    .slice(0, 2);

  document.getElementById('profileAvatar').textContent = initials;
  document.getElementById('profileName').textContent = currentUser.fullName || 'Student';
  document.getElementById('profileEmail').textContent = currentUser.email || '';
  document.getElementById('sidebarLang').textContent = currentUser.language || '—';
  document.getElementById('sidebarExp').textContent = currentUser.experience || '—';
}

// ============================================================
// MODALS
// ============================================================
function showLanguageModal() {
  document.getElementById('languageModal').classList.add('active');
}

function hideLanguageModal() {
  document.getElementById('languageModal').classList.remove('active');
}

function showExperienceModal() {
  document.getElementById('experienceModal').classList.add('active');
}

function hideExperienceModal() {
  document.getElementById('experienceModal').classList.remove('active');
}

// FIX: Modal button listeners moved here so DOM is guaranteed ready
function setupModalListeners() {
  // Language options
  document.querySelectorAll('#languageOptions .option-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('#languageOptions .option-btn').forEach(b => b.classList.remove('selected'));
      btn.classList.add('selected');
      document.getElementById('langNextBtn').disabled = false;
      document.getElementById('langNextBtn').dataset.selected = btn.dataset.value;
    });
  });

  // Language Continue button
  document.getElementById('langNextBtn').addEventListener('click', () => {
    const lang = document.getElementById('langNextBtn').dataset.selected;
    if (!lang) return;
    currentUser.language = lang;
    hideLanguageModal();
    showExperienceModal();
  });

  // Experience options
  document.querySelectorAll('#experienceOptions .option-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('#experienceOptions .option-btn').forEach(b => b.classList.remove('selected'));
      btn.classList.add('selected');
      document.getElementById('expSaveBtn').disabled = false;
      document.getElementById('expSaveBtn').dataset.selected = btn.dataset.value;
    });
  });

  // Experience Save button
  document.getElementById('expSaveBtn').addEventListener('click', async () => {
    const exp = document.getElementById('expSaveBtn').dataset.selected;
    if (!exp) return;
    currentUser.experience = exp;

    try {
      await updateUserProfile({
        language: currentUser.language,
        experience: currentUser.experience
      });
      updateStoredUser({ language: currentUser.language, experience: currentUser.experience });
      hideExperienceModal();
      renderSidebarProfile();
      addAiMessage(`🎉 Great! You've selected **${currentUser.language}** at **${currentUser.experience}** level. Click **Start Interview** when you're ready!`);
    } catch (err) {
      alert('Failed to save settings: ' + err.message);
    }
  });
}

// ============================================================
// EVENT LISTENERS
// ============================================================
function setupEventListeners() {
  document.getElementById('logoutBtn').addEventListener('click', () => {
    if (interviewActive && !confirm('Interview is active. Are you sure you want to logout?')) return;
    logout();
  });

  document.getElementById('changeSettingsBtn').addEventListener('click', () => {
    if (interviewActive) {
      alert('Please stop the interview before changing settings.');
      return;
    }
    showLanguageModal();
  });

  document.getElementById('startInterviewBtn').addEventListener('click', startInterviewSession);
  document.getElementById('stopInterviewBtn').addEventListener('click', stopInterviewSession);
  document.getElementById('sendBtn').addEventListener('click', sendAnswer);

  document.getElementById('chatInput').addEventListener('keydown', (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      sendAnswer();
    }
  });

  document.getElementById('voiceBtn').addEventListener('click', toggleMic);
}

// ============================================================
// VOICE SETUP
// ============================================================
function initVoice() {
  if (!isSpeechRecognitionSupported()) {
    document.getElementById('voiceBtn').title = 'Voice not supported in this browser';
    document.getElementById('voiceBtn').style.opacity = '0.4';
    return;
  }
 
  initSpeechRecognition(
    (transcript) => {
      document.getElementById('chatInput').value = transcript;
      document.getElementById('voiceBtn').classList.remove('recording');
	  console.log("Voice callback received:", transcript);
      setTimeout(sendAnswer, 2000);
    },
    () => {
      document.getElementById('voiceBtn').classList.add('recording');
      document.getElementById('voiceBtn').title = 'Recording... click to stop';
    },
    () => {
      document.getElementById('voiceBtn').classList.remove('recording');
      document.getElementById('voiceBtn').title = 'Click to speak';
    }
  );
}

// ============================================================
// INTERVIEW - Start
// ============================================================
async function startInterviewSession() {
  if (!currentUser.language || !currentUser.experience) {
    showLanguageModal();
    return;
  }

  interviewActive = true;
  questionCount = 0;
  conversationHistory = [];

  setInterviewUIActive(true);
  updateStatus('active', 'Interview in Progress');

  addAiMessage(`🚀 Starting your **${currentUser.language}** interview at **${currentUser.experience}** level. Generating first question...`);

  try {
    const result = await startInterview(currentUser.language, currentUser.experience);
    currentQuestion = result.question;
    questionCount++;
    updateQuestionCount();

    addAiMessage(`📋 **Question ${questionCount}:**\n\n${currentQuestion}`);
    conversationHistory.push({ role: 'model', content: currentQuestion });
    speakText(currentQuestion);

  } catch (err) {
    addAiMessage(`❌ Error starting interview: ${err.message}. Please check your API key in application.properties.`);
    interviewActive = false;
    setInterviewUIActive(false);
    updateStatus('', 'Ready to Start');
  }
}

// ============================================================
// INTERVIEW - Submit Answer
// ============================================================
async function sendAnswer() {
  if (!interviewActive) return;

  const input = document.getElementById('chatInput');
  const answer = input.value.trim();
  if (!answer) return;

  input.value = '';
  addUserMessage(answer);
  conversationHistory.push({ role: 'user', content: answer });

  const thinkingId = addAiMessage('🤔 Evaluating your answer...', true);
  setInputEnabled(false);

  try {
    const result = await submitAnswer({
      language: currentUser.language,
      experience: currentUser.experience,
      question: currentQuestion,
      studentAnswer: answer,
      conversationHistory: conversationHistory
    });

    removeMessage(thinkingId);

    const feedbackText = `✅ **Feedback:** ${result.feedback}\n\n📊 **Score:** ${result.score} ${result.isCorrect ? '👍' : '💡'}`;
    addFeedbackMessage(feedbackText);

    conversationHistory.push({ role: 'model', content: result.feedback });

    speakText(result.feedback, () => {
      if (interviewActive && result.nextQuestion) {
        setTimeout(() => speakText(result.nextQuestion), 500);
      }
    });

    if (interviewActive && result.nextQuestion) {
      currentQuestion = result.nextQuestion;
      questionCount++;
      updateQuestionCount();
      addAiMessage(`📋 **Question ${questionCount}:**\n\n${currentQuestion}`);
      conversationHistory.push({ role: 'model', content: currentQuestion });
    }

    setInputEnabled(true);
    document.getElementById('chatInput').focus();

  } catch (err) {
    removeMessage(thinkingId);
    addAiMessage(`❌ Error getting feedback: ${err.message}`);
    setInputEnabled(true);
  }
}

// ============================================================
// INTERVIEW - Stop & Final Report
// ============================================================
async function stopInterviewSession() {
  if (!interviewActive) return;

  interviewActive = false;
  setInterviewUIActive(false);
  updateStatus('', 'Generating Report...');
  stopSpeaking();

  addAiMessage('⏹ Interview stopped. Generating your performance report...');

  try {
    const result = await endInterview({
      language: currentUser.language,
      experience: currentUser.experience,
      conversationHistory: conversationHistory
    }, questionCount);

    addReportMessage(result.report);
    updateStatus('', 'Interview Complete');

    speakText(`Your interview is complete. You answered ${questionCount} questions. Check the report for detailed feedback.`);

  } catch (err) {
    addAiMessage(`❌ Error generating report: ${err.message}`);
    updateStatus('', 'Ready to Start');
  }
}

// ============================================================
// CHAT UI HELPERS
// ============================================================
let messageIdCounter = 0;

function addAiMessage(text, isTemp = false) {
  const id = 'msg-' + (++messageIdCounter);
  const time = getCurrentTime();
  const html = `
    <div class="message ai-message" id="${id}">
      <div class="message-avatar">🤖</div>
      <div>
        <div class="message-bubble">${formatText(text)}</div>
        <div class="message-time">${time}</div>
      </div>
    </div>
  `;
  appendToChat(html);
  return id;
}

function addUserMessage(text) {
  const id = 'msg-' + (++messageIdCounter);
  const time = getCurrentTime();
  const initials = (currentUser?.fullName || 'U').split(' ').map(n => n[0]).join('').slice(0, 2).toUpperCase();
  const html = `
    <div class="message user-message" id="${id}">
      <div class="message-avatar" style="background:linear-gradient(135deg,var(--gold),#c9a84c);color:#1a1200">${initials}</div>
      <div>
        <div class="message-bubble">${escapeHtml(text)}</div>
        <div class="message-time">${time}</div>
      </div>
    </div>
  `;
  appendToChat(html);
  return id;
}

function addFeedbackMessage(text) {
  const id = 'msg-' + (++messageIdCounter);
  const time = getCurrentTime();
  const html = `
    <div class="message ai-message" id="${id}">
      <div class="message-avatar" style="background:linear-gradient(135deg,var(--success),#2e8b6e)">✅</div>
      <div>
        <div class="message-bubble feedback-bubble">${formatText(text)}</div>
        <div class="message-time">${time}</div>
      </div>
    </div>
  `;
  appendToChat(html);
  return id;
}

// FIX: Use formatText (not escapeHtml) so newlines and bold render correctly in report
function addReportMessage(text) {
  const id = 'msg-' + (++messageIdCounter);
  const time = getCurrentTime();
  const html = `
    <div class="message ai-message" id="${id}">
      <div class="message-avatar" style="background:linear-gradient(135deg,var(--gold),#c9a84c);color:#1a1200">📊</div>
      <div>
        <div class="message-bubble report-bubble">${formatText(text)}</div>
        <div class="message-time">${time}</div>
      </div>
    </div>
  `;
  appendToChat(html);
  return id;
}

function removeMessage(id) {
  const el = document.getElementById(id);
  if (el) el.remove();
}

function appendToChat(html) {
  const chat = document.getElementById('chatMessages');
  chat.insertAdjacentHTML('beforeend', html);
  chat.scrollTop = chat.scrollHeight;
}

// ============================================================
// UI STATE
// ============================================================
function setInterviewUIActive(active) {
  document.getElementById('startInterviewBtn').disabled = active;
  document.getElementById('stopInterviewBtn').disabled = !active;
  setInputEnabled(active);
}

function setInputEnabled(enabled) {
  document.getElementById('chatInput').disabled = !enabled;
  document.getElementById('sendBtn').disabled = !enabled;
  document.getElementById('voiceBtn').disabled = !enabled;
  document.getElementById('aiStatus').textContent = enabled ? 'Ready for answer' : 'Processing...';
}

function updateStatus(type, text) {
  const dot = document.getElementById('statusDot');
  const statusText = document.getElementById('statusText');
  const sessionStatus = document.getElementById('sessionStatus');

  dot.className = 'status-dot' + (type === 'active' ? ' active' : '');
  statusText.textContent = text;
  sessionStatus.textContent = type === 'active' ? 'Active' : 'Idle';
  sessionStatus.style.color = type === 'active' ? 'var(--success)' : 'var(--text-muted)';
}

function updateQuestionCount() {
  document.getElementById('questionCount').textContent = questionCount;
}

// ============================================================
// TEXT UTILITIES
// ============================================================
function formatText(text) {
  return escapeHtml(text)
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    .replace(/\n/g, '<br>');
}

function escapeHtml(text) {
  const div = document.createElement('div');
  div.appendChild(document.createTextNode(text || ''));
  return div.innerHTML;
}

function getCurrentTime() {
  return new Date().toLocaleTimeString('en-US', {
    hour: '2-digit',
    minute: '2-digit'
  });
}
