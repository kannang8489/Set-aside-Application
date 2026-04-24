import PropTypes from 'prop-types';
import './Card.css';

/**
 * Atomic Card component.
 *
 * A styled surface container with optional title and actions slot.
 */
function Card({
  title,
  children,
  actions,
  variant = 'default',
  padding = 'md',
  className = '',
  ...rest
}) {
  const classes = [
    'card-atom',
    `card-atom--${variant}`,
    `card-atom--pad-${padding}`,
    className,
  ]
    .filter(Boolean)
    .join(' ');

  return (
    <div className={classes} {...rest}>
      {(title || actions) && (
        <div className="card-atom__header">
          {title && <h3 className="card-atom__title">{title}</h3>}
          {actions && <div className="card-atom__actions">{actions}</div>}
        </div>
      )}
      <div className="card-atom__body">{children}</div>
    </div>
  );
}

Card.propTypes = {
  title:     PropTypes.string,
  children:  PropTypes.node.isRequired,
  actions:   PropTypes.node,
  variant:   PropTypes.oneOf(['default', 'flat', 'outlined']),
  padding:   PropTypes.oneOf(['sm', 'md', 'lg']),
  className: PropTypes.string,
};

export default Card;
