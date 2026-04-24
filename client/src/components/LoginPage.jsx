import { useState, useCallback, useEffect } from 'react';
import { login, clearAuth } from '../services/authService';
import { useAppActions } from '../context/index.js';
import { Button, Input } from './atoms/index.js';
import '../App.css';

/**
 * LoginPage — ThemeToggle removed from here.
 * Dark mode toggle is in the Navbar (authenticated shell only).
 */
export default function LoginPage({ onLoginSuccess, onGoToRegister }) {
  const { loginSuccess } = useAppActions();

  // Clear any stale/expired token from a previous session so the login
  // form always starts from a clean unauthenticated state.
  useEffect(() => { clearAuth(); }, []);

  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error,    setError]    = useState('');
  const [loading,  setLoading]  = useState(false);

  const handleSubmit = useCallback(
    async (e) => {
      e.preventDefault();
      setError('');
      setLoading(true);
      try {
        const data = await login(username, password);
        loginSuccess({ username: data.username, roles: data.roles });
        onLoginSuccess();
      } catch (err) {
        setError(err.message || 'Invalid username or password.');
      } finally {
        setLoading(false);
      }
    },
    [username, password, onLoginSuccess, loginSuccess]
  );

  return (
    <div className="auth-shell">
      {/* ── Left branding panel ── */}
      <div className="auth-left">
        <div className="auth-branding">
          <div className="auth-branding__logo">🏦</div>
          <h1 className="auth-branding__title">Set-Aside<br />Application Portal</h1>
          <p className="auth-branding__subtitle">
            Streamlined set-aside program management for
            Federal Home Loan Bank members.
          </p>
          <div className="auth-features">
            <div className="auth-feature">
              <div className="auth-feature__icon">📋</div>
              <span>Manage set-aside applications end-to-end</span>
            </div>
            <div className="auth-feature">
              <div className="auth-feature__icon">💰</div>
              <span>Track fund allocations in real time</span>
            </div>
            <div className="auth-feature">
              <div className="auth-feature__icon">🔒</div>
              <span>Role-based access &amp; secure JWT authentication</span>
            </div>
          </div>
        </div>
      </div>

      {/* ── Right form panel — NO ThemeToggle here ── */}
      <div className="auth-right">
        <div className="auth-form-wrap">
          <h2 className="auth-form-title">Welcome back</h2>
          <p className="auth-form-subtitle">Sign in to your account to continue</p>
          <p className="auth-form-subtitle" style={{fontSize:'0.72rem',marginTop:'4px',color:'#9b9fbf'}}>
            Default credentials — admin&nbsp;/&nbsp;admin123
          </p>

          {error && (
            <div className="auth-error" style={{ marginBottom: 'var(--space-md)' }}>
              <span>⚠</span> {error}
            </div>
          )}

          <form onSubmit={handleSubmit} className="auth-form">
            <Input
              id="login-username"
              label="Username"
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="Enter your username"
              required
              autoComplete="username"
            />
            <Input
              id="login-password"
              label="Password"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Enter your password"
              required
              autoComplete="current-password"
            />
            <Button
              type="submit"
              disabled={loading}
              fullWidth
              size="md"
              style={{ marginTop: 'var(--space-sm)' }}
            >
              {loading ? 'Signing in…' : 'Sign In'}
            </Button>
          </form>

          <p className="auth-switch">
            Don&apos;t have an account?{' '}
            <button type="button" onClick={onGoToRegister} className="auth-link-btn">
              Create account
            </button>
          </p>
        </div>
      </div>
    </div>
  );
}
