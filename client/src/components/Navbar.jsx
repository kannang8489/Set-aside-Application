import PropTypes from 'prop-types';
import { ThemeToggle } from './atoms/index.js';
import '../App.css';

const VIEW_LABELS = {
  'funding-rounds': 'Funding Rounds',
  'reservation-home': 'My Reservations',
  'initiate-step-1': 'Initiation - Step 1',
  'initiate-step-2': 'Initiation - Step 2',
  'reservation-step-3': 'Step 3 - Household',
  'reservation-step-4': 'Step 4 - Documents',
  'reservation-step-5': 'Step 5 - Review',
  'diagnostics':      'System Diagnostics',
};

/**
 * Navbar — sticky top bar.
 * ThemeToggle lives HERE only — not on auth pages.
 */
export default function Navbar({ activeView, user, onLogout, onNavigate }) {
  const initials = user?.username
    ? user.username.slice(0, 2).toUpperCase()
    : 'U';

  return (
    <header className="navbar">
      <div className="navbar__left">
        <div className="navbar__logo-minimal" onClick={() => onNavigate('funding-rounds')} style={{ cursor: 'pointer', display: 'flex', alignItems: 'center', marginRight: '2rem' }}>
          <span style={{ fontSize: '1.5rem', marginRight: '0.5rem' }}>🏦</span>
          <strong style={{ fontSize: '1rem', color: 'var(--color-primary)' }}>Set-Aside Portal</strong>
        </div>

        <nav className="navbar__nav" style={{ display: 'flex', gap: '1.5rem' }}>
          <button 
            className={`nav-link ${activeView === 'funding-rounds' ? 'active' : ''}`} 
            onClick={() => onNavigate('funding-rounds')}
            style={{ background: 'none', border: 'none', cursor: 'pointer', padding: '0.5rem', fontSize: '0.9rem', color: activeView === 'funding-rounds' ? 'var(--color-primary)' : 'var(--color-text-muted)', fontWeight: activeView === 'funding-rounds' ? '600' : '400' }}
          >
            Funding Rounds
          </button>
          <button 
            className={`nav-link ${(activeView === 'my-reservations' || activeView.includes('reservation') || activeView.includes('initiate')) ? 'active' : ''}`} 
            onClick={() => onNavigate('my-reservations')}
            style={{ background: 'none', border: 'none', cursor: 'pointer', padding: '0.5rem', fontSize: '0.9rem', color: (activeView === 'my-reservations' || activeView.includes('reservation') || activeView.includes('initiate')) ? 'var(--color-primary)' : 'var(--color-text-muted)', fontWeight: (activeView === 'my-reservations' || activeView.includes('reservation') || activeView.includes('initiate')) ? '600' : '400' }}
          >
            My Reservations
          </button>
          <button 
            className={`nav-link ${activeView === 'diagnostics' ? 'active' : ''}`} 
            onClick={() => onNavigate('diagnostics')}
            style={{ background: 'none', border: 'none', cursor: 'pointer', padding: '0.5rem', fontSize: '0.9rem', color: activeView === 'diagnostics' ? 'var(--color-primary)' : 'var(--color-text-muted)', fontWeight: activeView === 'diagnostics' ? '600' : '400' }}
          >
            Diagnostics
          </button>
        </nav>
      </div>

      <div className="navbar__right">
        {/* Dark / Light mode toggle — top-right corner of navbar */}
        <ThemeToggle size="sm" />

        <button className="navbar__action-btn" title="Notifications">
          🔔
          <span className="navbar__notif-dot" />
        </button>

        <button className="navbar__user-chip" onClick={onLogout} title="Sign out">
          <div className="navbar__chip-avatar">{initials}</div>
          <span className="navbar__chip-name">{user?.username}</span>
          <span style={{ fontSize: '0.7rem', color: 'var(--color-text-dim)', marginLeft: '2px' }}>▾</span>
        </button>
      </div>
    </header>
  );
}

Navbar.propTypes = {
  activeView: PropTypes.string.isRequired,
  user:       PropTypes.object,
  onLogout:   PropTypes.func.isRequired,
  onNavigate: PropTypes.func.isRequired,
};