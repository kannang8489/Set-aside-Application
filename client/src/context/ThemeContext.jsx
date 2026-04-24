import { createContext, useContext, useEffect, useCallback } from 'react';
import PropTypes from 'prop-types';
import { useAppState, useAppActions } from './AppHooks';

const ThemeContext = createContext(null);

function applyThemeToDocument(theme) {
  document.documentElement.setAttribute('data-theme', theme);
}

/**
 * ThemeProvider
 *
 * Reads `theme` from the global AppContext state (already managed there)
 * and synchronises it to the DOM as `data-theme` on <html>.  Exposes
 * `theme` and `toggleTheme` to any descendant via `useTheme()`.
 *
 * Must be rendered inside <AppProvider>.
 */
export function ThemeProvider({ children }) {
  const { theme }         = useAppState();
  const { toggleTheme }   = useAppActions();

  useEffect(() => {
    applyThemeToDocument(theme);
    localStorage.setItem('theme', theme);
  }, [theme]);

  const handleToggle = useCallback(() => {
    toggleTheme();
  }, [toggleTheme]);

  return (
    <ThemeContext.Provider value={{ theme, toggleTheme: handleToggle }}>
      {children}
    </ThemeContext.Provider>
  );
}

ThemeProvider.propTypes = {
  children: PropTypes.node.isRequired,
};

/**
 * useTheme — returns `{ theme, toggleTheme }` for any component that
 * needs to read or switch the active colour scheme.
 *
 * Must be used inside <ThemeProvider>.
 */
// eslint-disable-next-line react-refresh/only-export-components
export function useTheme() {
  const ctx = useContext(ThemeContext);
  if (!ctx) throw new Error('useTheme must be used inside <ThemeProvider>');
  return ctx;
}
