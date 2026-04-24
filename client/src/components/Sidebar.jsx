import PropTypes from 'prop-types';
import '../App.css';

const NAV_SECTIONS = [
  {
    label: 'Program',
    items: [
      { id: 'funding-rounds',    icon: '🏦', label: 'Funding Rounds'    },
      { id: 'my-reservations', icon: '📋', label: 'My Reservations'   },
    ],
  },
  {
    label: 'System',
    items: [
      { id: 'diagnostics', icon: '🔧', label: 'Diagnostics' },
    ],
  },
];

export default function Sidebar({ activeView, onNavigate, user, onLogout }) {
  const initials = user?.username
    ? user.username.slice(0, 2).toUpperCase()
    : 'U';

  /* Highlight my-reservations also when on initiate steps */
  const isReservationActive = [
    'my-reservations', 'reservation-home', 'initiate-step-1', 'initiate-step-2',
    'reservation-step-3', 'reservation-step-4', 'reservation-step-5',
    'screen-3', 'screen-4', 'screen-5',
  ].includes(activeView);

  function isActive(id) {
    if (id === 'my-reservations') return isReservationActive;
    return activeView === id;
  }

  return (
    <aside className="sidebar">
      {/* Logo */}
      <div className="sidebar__logo">
        <div className="sidebar__logo-icon">🏦</div>
        <div className="sidebar__logo-text">
          Set-Aside Portal
          <span>FHLB Member System</span>
        </div>
      </div>

      {/* Navigation */}
      <nav className="sidebar__nav">
        {NAV_SECTIONS.map((section) => (
          <div key={section.label}>
            <div className="sidebar__section-label">{section.label}</div>
            {section.items.map((item) => (
              <button
                key={item.id}
                className={`nav-item${isActive(item.id) ? ' active' : ''}`}
                onClick={() => onNavigate(item.id)}
              >
                <span className="nav-item__icon">{item.icon}</span>
                {item.label}
              </button>
            ))}
          </div>
        ))}
      </nav>

      {/* User footer */}
      <div className="sidebar__footer">
        <div className="sidebar__user" onClick={onLogout} title="Click to sign out">
          <div className="sidebar__avatar">{initials}</div>
          <div className="sidebar__user-info">
            <div className="sidebar__username">{user?.username}</div>
            <div className="sidebar__role">{user?.roles?.[0] ?? 'ROLE_USER'}</div>
          </div>
          <span style={{ color: 'rgba(255,255,255,0.3)', fontSize: '0.75rem' }}>↪</span>
        </div>
      </div>
    </aside>
  );
}

Sidebar.propTypes = {
  activeView: PropTypes.string.isRequired,
  onNavigate: PropTypes.func.isRequired,
  user:       PropTypes.object,
  onLogout:   PropTypes.func.isRequired,
};
