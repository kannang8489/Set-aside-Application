import { useState, useCallback } from 'react';
import { register } from '../services/authService';
import { Button, Input } from './atoms/index.js';
import '../App.css';

/**
 * RegisterPage — ThemeToggle removed from here.
 * Dark mode toggle is in the Navbar (authenticated shell only).
 */
export default function RegisterPage({ onRegisterSuccess, onGoToLogin }) {
  const [username, setUsername] = useState('');
  const [fullName, setFullName] = useState('');
  const [email,    setEmail]    = useState('');
  const [password, setPassword] = useState('');
  const [confirm,  setConfirm]  = useState('');
  const [error,    setError]    = useState('');
  const [success,  setSuccess]  = useState('');
  const [loading,  setLoading]  = useState(false);

  const handleSubmit = useCallback(
    async (e) => {
      e.preventDefault();
      setError(''); setSuccess('');
      if (password !== confirm) { setError('Passwords do not match.'); return; }
      if (password.length < 8)  { setError('Password must be at least 8 characters.'); return; }
      setLoading(true);
      try {
        const data = await register(username, password, fullName, email);
        setSuccess(data.message || 'Account created! Redirecting to sign in…');
        setTimeout(onRegisterSuccess, 1500);
      } catch (err) {
        setError(err.message || 'Registration failed. Please try again.');
      } finally {
        setLoading(false);
      }
    },
    [username, password, confirm, fullName, email, onRegisterSuccess]
  );

  return (
    <div className="auth-shell">
      {/* ── Left branding panel ── */}
      <div className="auth-left">
        <div className="auth-branding">
          <div className="auth-branding__logo">🏦</div>
          <h1 className="auth-branding__title">Join the<br />Portal Today</h1>
          <p className="auth-branding__subtitle">
            Create your account and start managing set-aside
            applications for your institution.
          </p>
          <div className="auth-features">
            <div className="auth-feature">
              <div className="auth-feature__icon">⚡</div>
              <span>Get started in under a minute</span>
            </div>
            <div className="auth-feature">
              <div className="auth-feature__icon">🛡️</div>
              <span>Enterprise-grade security &amp; compliance</span>
            </div>
            <div className="auth-feature">
              <div className="auth-feature__icon">📊</div>
              <span>Full audit trail &amp; reporting</span>
            </div>
          </div>
        </div>
      </div>

      {/* ── Right form panel — NO ThemeToggle here ── */}
      <div className="auth-right">
        <div className="auth-form-wrap">
          <h2 className="auth-form-title">Create account</h2>
          <p className="auth-form-subtitle">Fill in your details to get started</p>

          {error   && <div className="auth-error" style={{ marginBottom: 'var(--space-md)' }}><span>⚠</span> {error}</div>}
          {success && <div className="auth-success" style={{ marginBottom: 'var(--space-md)' }}>✓ {success}</div>}

          <form onSubmit={handleSubmit} className="auth-form">
            <Input
              id="reg-username"
              label="Username"
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="Choose a username"
              required
              autoComplete="username"
            />
            <Input
              id="reg-fullname"
              label="Full Name"
              type="text"
              value={fullName}
              onChange={(e) => setFullName(e.target.value)}
              placeholder="Your full name"
              autoComplete="name"
            />
            <Input
              id="reg-email"
              label="Email Address"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="you@example.com"
              required
              autoComplete="email"
            />
            <Input
              id="reg-password"
              label="Password"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Min. 8 characters"
              required
              autoComplete="new-password"
            />
            <Input
              id="reg-confirm"
              label="Confirm Password"
              type="password"
              value={confirm}
              onChange={(e) => setConfirm(e.target.value)}
              placeholder="Repeat your password"
              required
              autoComplete="new-password"
            />
            <Button type="submit" disabled={loading} fullWidth size="md" style={{ marginTop: 'var(--space-sm)' }}>
              {loading ? 'Creating account…' : 'Create Account'}
            </Button>
          </form>

          <p className="auth-switch">
            Already have an account?{' '}
            <button type="button" onClick={onGoToLogin} className="auth-link-btn">
              Sign in
            </button>
          </p>
        </div>
      </div>
    </div>
  );
}
