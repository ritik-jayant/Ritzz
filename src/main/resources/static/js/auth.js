/**
 * auth.js - Authentication helper functions for Ritzz
 *
 * Common utilities shared across login, signup, and dashboard pages.
 */

/**
 * Get user data stored in localStorage after login.
 * Returns null if not logged in.
 */
function getStoredUser() {
  const userJson = localStorage.getItem('ritzz_user');
  if (!userJson) return null;
  try {
    return JSON.parse(userJson);
  } catch {
    return null;
  }
}

/**
 * Check if user is currently logged in.
 * Redirects to login page if not authenticated.
 * Call this at the top of protected pages (dashboard.html).
 */
function requireAuth() {
  const token = localStorage.getItem('ritzz_token');
  if (!token) {
    window.location.href = 'login.html';
    return false;
  }
  return true;
}

/**
 * Log the user out.
 * Clears localStorage and redirects to login page.
 */
function logout() {
  localStorage.removeItem('ritzz_token');
  localStorage.removeItem('ritzz_user');
  window.location.href = 'login.html';
}

/**
 * Update the stored user data (e.g., after saving language/experience).
 * @param {Object} updates - Fields to update { language, experience }
 */
function updateStoredUser(updates) {
  const user = getStoredUser() || {};
  const updated = { ...user, ...updates };
  localStorage.setItem('ritzz_user', JSON.stringify(updated));
}