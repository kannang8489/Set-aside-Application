import PropTypes from 'prop-types';
import './Input.css';

/**
 * Atomic Input component.
 *
 * Wraps a label + input field + optional error/helper text into a
 * self-contained, accessible field group.
 */
function Input({
  id,
  label,
  type = 'text',
  value,
  onChange,
  placeholder = '',
  required = false,
  disabled = false,
  error = '',
  helperText = '',
  autoComplete,
  className = '',
  inputRef,
  ...rest
}) {
  return (
    <div className={`field ${error ? 'field--error' : ''} ${className}`}>
      {label && (
        <label htmlFor={id} className="field__label">
          {label}
          {required && <span className="field__required" aria-hidden="true"> *</span>}
        </label>
      )}
      <input
        id={id}
        type={type}
        value={value}
        onChange={onChange}
        placeholder={placeholder}
        required={required}
        disabled={disabled}
        autoComplete={autoComplete}
        className="field__input"
        aria-invalid={Boolean(error)}
        aria-describedby={
          error ? `${id}-error` : helperText ? `${id}-helper` : undefined
        }
        ref={inputRef}
        {...rest}
      />
      {error && (
        <span id={`${id}-error`} className="field__error" role="alert">
          {error}
        </span>
      )}
      {!error && helperText && (
        <span id={`${id}-helper`} className="field__helper">
          {helperText}
        </span>
      )}
    </div>
  );
}

Input.propTypes = {
  id:           PropTypes.string.isRequired,
  label:        PropTypes.string,
  type:         PropTypes.string,
  value:        PropTypes.string.isRequired,
  onChange:     PropTypes.func.isRequired,
  placeholder:  PropTypes.string,
  required:     PropTypes.bool,
  disabled:     PropTypes.bool,
  error:        PropTypes.string,
  helperText:   PropTypes.string,
  autoComplete: PropTypes.string,
  className:    PropTypes.string,
  inputRef:     PropTypes.oneOfType([PropTypes.func, PropTypes.object]),
};

export default Input;
