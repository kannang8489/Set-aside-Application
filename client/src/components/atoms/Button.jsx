import { useCallback } from 'react';
import PropTypes from 'prop-types';
import './Button.css';

/**
 * Atomic Button component.
 *
 * Variants: 'primary' | 'secondary' | 'danger' | 'ghost'
 * Sizes:    'sm' | 'md' | 'lg'
 */
function Button({
  children,
  onClick,
  type = 'button',
  variant = 'primary',
  size = 'md',
  disabled = false,
  fullWidth = false,
  className = '',
  ...rest
}) {
  const handleClick = useCallback(
    (e) => {
      if (!disabled && onClick) onClick(e);
    },
    [disabled, onClick]
  );

  const classes = [
    'btn',
    `btn--${variant}`,
    `btn--${size}`,
    fullWidth ? 'btn--full' : '',
    className,
  ]
    .filter(Boolean)
    .join(' ');

  return (
    <button
      type={type}
      className={classes}
      disabled={disabled}
      onClick={handleClick}
      {...rest}
    >
      {children}
    </button>
  );
}

Button.propTypes = {
  children:  PropTypes.node.isRequired,
  onClick:   PropTypes.func,
  type:      PropTypes.oneOf(['button', 'submit', 'reset']),
  variant:   PropTypes.oneOf(['primary', 'secondary', 'danger', 'ghost']),
  size:      PropTypes.oneOf(['sm', 'md', 'lg']),
  disabled:  PropTypes.bool,
  fullWidth: PropTypes.bool,
  className: PropTypes.string,
};

export default Button;
