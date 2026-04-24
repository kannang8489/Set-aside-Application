import PropTypes from 'prop-types';
import { useTheme } from '../../context/ThemeContext.jsx';
import './ThemeToggle.css';

/**
 * ThemeToggle — atomic icon-button that switches between light and dark mode.
 *
 * Uses the sun (☀) icon for dark mode (click → go light) and the
 * moon (☾) icon for light mode (click → go dark), matching the
 * common pattern of "click to switch to the other mode".
 *
 * Integrates with ThemeContext; no props required for basic use.
 *
 * @param {{ className?: string, size?: 'sm' | 'md' | 'lg' }} props
 */
function ThemeToggle({ className = '', size = 'md' }) {
  const { theme, toggleTheme } = useTheme();

  const isDark = theme === 'dark';
  const label  = isDark ? 'Switch to light mode' : 'Switch to dark mode';
  const icon   = isDark ? '☀' : '☾';

  const classes = [
    'theme-toggle',
    `theme-toggle--${size}`,
    isDark ? 'theme-toggle--dark' : 'theme-toggle--light',
    className,
  ]
    .filter(Boolean)
    .join(' ');

  return (
    <button
      type="button"
      className={classes}
      onClick={toggleTheme}
      aria-label={label}
      title={label}
    >
      <span className="theme-toggle__icon" aria-hidden="true">
        {icon}
      </span>
    </button>
  );
}

ThemeToggle.propTypes = {
  className: PropTypes.string,
  size:      PropTypes.oneOf(['sm', 'md', 'lg']),
};

export default ThemeToggle;
