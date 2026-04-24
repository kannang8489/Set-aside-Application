import { useReducer, useMemo } from 'react';
import PropTypes from 'prop-types';
import {
  getUser,
  isAuthenticated,
  clearAuth,
} from '../services/authService';
import { AppStateContext, AppDispatchContext } from './AppHooks';

// ---------------------------------------------------------------------------
// Initial state
// ---------------------------------------------------------------------------

/**
 * Resolve initial theme from localStorage, falling back to 'light'.
 * The inline script in index.html has already set data-theme on <html>
 * before React mounts, so this value will always match the DOM.
 *
 * @returns {'light' | 'dark'}
 */
function resolveInitialTheme() {
  const saved = localStorage.getItem('theme');
  return saved === 'dark' ? 'dark' : 'light';
}

/** @type {AppState} */
const initialState = {
  user:   getUser(),
  authed: isAuthenticated(),
  status: 'idle',
  error:  null,
  theme:  resolveInitialTheme(),
};

// ---------------------------------------------------------------------------
// Action types
// ---------------------------------------------------------------------------

const ActionTypes = {
  LOGIN_SUCCESS:  'LOGIN_SUCCESS',
  LOGOUT:         'LOGOUT',
  SET_STATUS:     'SET_STATUS',
  SET_ERROR:      'SET_ERROR',
  CLEAR_ERROR:    'CLEAR_ERROR',
  TOGGLE_THEME:   'TOGGLE_THEME',
};

// ---------------------------------------------------------------------------
// Reducer
// ---------------------------------------------------------------------------

function appReducer(state, action) {
  switch (action.type) {
    case ActionTypes.LOGIN_SUCCESS:
      return { ...state, user: action.payload, authed: true, error: null, status: 'idle' };
    case ActionTypes.LOGOUT:
      return { ...state, user: null, authed: false, status: 'idle', error: null };
    case ActionTypes.SET_STATUS:
      return { ...state, status: action.payload };
    case ActionTypes.SET_ERROR:
      return { ...state, error: action.payload, status: 'error' };
    case ActionTypes.CLEAR_ERROR:
      return { ...state, error: null, status: 'idle' };
    case ActionTypes.TOGGLE_THEME:
      return { ...state, theme: state.theme === 'dark' ? 'light' : 'dark' };
    default:
      return state;
  }
}

// ---------------------------------------------------------------------------
// Provider
// ---------------------------------------------------------------------------

/**
 * AppProvider — wraps the application and exposes global state.
 * Use useAppState() to read state and useAppActions() to mutate it.
 */
export function AppProvider({ children }) {
  const [state, dispatch] = useReducer(appReducer, initialState);

  const actions = useMemo(
    () => ({
      /** Sync global auth state after a successful login. */
      loginSuccess: (userData) =>
        dispatch({ type: ActionTypes.LOGIN_SUCCESS, payload: userData }),

      /** Clear auth storage and reset state. */
      logout: () => {
        clearAuth();
        dispatch({ type: ActionTypes.LOGOUT });
      },

      /** Signal a global async operation is in progress. */
      setLoading: () =>
        dispatch({ type: ActionTypes.SET_STATUS, payload: 'loading' }),

      /** Record a global error message. */
      setError: (message) =>
        dispatch({ type: ActionTypes.SET_ERROR, payload: message }),

      /** Dismiss the current global error. */
      clearError: () =>
        dispatch({ type: ActionTypes.CLEAR_ERROR }),

      /** Toggle light / dark theme preference. */
      toggleTheme: () =>
        dispatch({ type: ActionTypes.TOGGLE_THEME }),
    }),
    []
  );

  return (
    <AppStateContext.Provider value={state}>
      <AppDispatchContext.Provider value={actions}>
        {children}
      </AppDispatchContext.Provider>
    </AppStateContext.Provider>
  );
}

AppProvider.propTypes = {
  children: PropTypes.node.isRequired,
};

export default AppProvider;