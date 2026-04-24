/**
 * authService.js
 * All API calls use relative URLs (no host prefix).
 * In Docker: Nginx proxies /api/* → backend:8080
 * In local dev: Vite proxy forwards /api/* → localhost:8080
 */

const API_URL = import.meta.env.VITE_API_URL || '';
const TOKEN_KEY = 'auth_token';
const USER_KEY  = 'auth_user';

export function getToken()        { return localStorage.getItem(TOKEN_KEY); }
export function getUser()         { const r = localStorage.getItem(USER_KEY); return r ? JSON.parse(r) : null; }
export function isAuthenticated() { return Boolean(getToken()); }
export function hasRole(role)     { const u = getUser(); return u ? u.roles.includes(role) : false; }
export function authHeader()      { const t = getToken(); return t ? { Authorization: `Bearer ${t}` } : {}; }
export function clearAuth()       { localStorage.removeItem(TOKEN_KEY); localStorage.removeItem(USER_KEY); }
export function logout()          { clearAuth(); }

/**
 * POST /api/v1/auth/login
 * Returns the LoginResponse and stores token in localStorage.
 */
export async function login(username, password) {
  const response = await fetch(`${API_URL}/api/v1/auth/login`, {
    method:  'POST',
    headers: { 'Content-Type': 'application/json' },
    body:    JSON.stringify({ username, password }),
  });

  if (!response.ok) {
    const err = await response.json().catch(() => ({}));
    throw new Error(err.message || `Login failed (${response.status})`);
  }

  const data = await response.json();
  localStorage.setItem(TOKEN_KEY, data.accessToken);
  localStorage.setItem(USER_KEY,  JSON.stringify({ username: data.username, roles: data.roles }));
  return data;
}

/**
 * POST /api/v1/auth/register
 * Creates a new user account.
 */
export async function register(username, password, fullName, email) {
  const response = await fetch(`${API_URL}/api/v1/auth/register`, {
    method:  'POST',
    headers: { 'Content-Type': 'application/json' },
    body:    JSON.stringify({ username, password, fullName, email }),
  });

  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data.message || `Registration failed (${response.status})`);
  return data;
}
