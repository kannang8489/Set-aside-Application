import { createContext, useContext } from 'react';

export const AppStateContext    = createContext(null);
export const AppDispatchContext = createContext(null);

/**
 * Returns the current global app state.
 * Must be used inside <AppProvider>.
 */
export function useAppState() {
  const ctx = useContext(AppStateContext);
  if (!ctx) throw new Error('useAppState must be used inside <AppProvider>');
  return ctx;
}

/**
 * Returns stable action dispatchers for mutating global state.
 * Must be used inside <AppProvider>.
 */
export function useAppActions() {
  const ctx = useContext(AppDispatchContext);
  if (!ctx) throw new Error('useAppActions must be used inside <AppProvider>');
  return ctx;
}