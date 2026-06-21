/**
 * api.js - Centralized API communication layer for Ritzz
 *
 * All functions that communicate with the Spring Boot backend
 * are defined here. This keeps backend URLs and headers in one place.
 */

const API_BASE = '/api';

/**
 * Get the stored JWT token from localStorage.
 * Returns null if not logged in.
 */
function getToken() {
  return localStorage.getItem('ritzz_token');
}

/**
 * Build standard headers for authenticated requests.
 * Includes the JWT token in the Authorization header.
 */
function authHeaders() {
  return {
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${getToken()}`
  };
}

/**
 * Generic fetch wrapper that handles errors consistently.
 * Throws an error with the server's error message if request fails.
 */
async function apiFetch(url, options = {}) {
  const response = await fetch(url, options);
  const data = await response.json();

  if (!response.ok) {
    // Server returned an error - use the error message from response
    throw new Error(data.error || data.message || 'Request failed');
  }

  return data;
}

// ============================================================
// AUTH APIs
// ============================================================

/**
 * POST /api/auth/signup
 * Register a new student.
 * @param {Object} userData - { fullName, email, dob, password }
 */
async function signup(userData) {
  return apiFetch(`${API_BASE}/auth/signup`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(userData)
  });
}

/**
 * POST /api/auth/login
 * Login with email and password.
 * @param {Object} credentials - { email, password }
 * @returns {Object} - { token, fullName, email, language, experience }
 */
async function login(credentials) {
  return apiFetch(`${API_BASE}/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(credentials)
  });
}

// ============================================================
// USER PROFILE APIs
// ============================================================

/**
 * GET /api/user/profile
 * Fetch the current user's profile (requires JWT).
 * @returns {Object} - { fullName, email, language, experience }
 */
async function getUserProfile() {
  return apiFetch(`${API_BASE}/user/profile`, {
    method: 'GET',
    headers: authHeaders()
  });
}

/**
 * PUT /api/user/update-profile
 * Save language and experience selection.
 * @param {Object} data - { language, experience }
 */
async function updateUserProfile(data) {
  return apiFetch(`${API_BASE}/user/update-profile`, {
    method: 'PUT',
    headers: authHeaders(),
    body: JSON.stringify(data)
  });
}

// ============================================================
// INTERVIEW APIs
// ============================================================

/**
 * POST /api/interview/start
 * Start a new interview session and get the first question.
 * @param {string} language - Selected programming language
 * @param {string} experience - Experience level
 * @returns {Object} - { question, message }
 */
async function startInterview(language, experience) {
  return apiFetch(
    `${API_BASE}/interview/start?language=${encodeURIComponent(language)}&experience=${encodeURIComponent(experience)}`,
    {
      method: 'POST',
      headers: authHeaders()
    }
  );
}

/**
 * POST /api/interview/answer
 * Submit student's answer and get AI feedback + next question.
 * @param {Object} interviewData - { language, experience, question, studentAnswer, conversationHistory }
 * @returns {Object} - { feedback, nextQuestion, isCorrect, score, isFinal }
 */
async function submitAnswer(interviewData) {
  return apiFetch(`${API_BASE}/interview/answer`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(interviewData)
  });
}

/**
 * POST /api/interview/end
 * End the interview and generate the final performance report.
 * @param {Object} interviewData - { language, experience, conversationHistory }
 * @param {number} totalQuestions - How many questions were asked
 * @returns {Object} - { report, message }
 */
async function endInterview(interviewData, totalQuestions) {
  return apiFetch(
    `${API_BASE}/interview/end?totalQuestions=${totalQuestions}`,
    {
      method: 'POST',
      headers: authHeaders(),
      body: JSON.stringify(interviewData)
    }
  );
}