import { useState, useCallback, useEffect } from 'react';
import passwordResetService from '../services/passwordResetService';
import type { PasswordResetState } from '../types/PasswordReset';

export function usePasswordReset() {
  const [state, setState] = useState<PasswordResetState>({
    step: 'email',
    loading: false,
    error: null,
  });

  const [errorTimeout, setErrorTimeout] = useState<NodeJS.Timeout | null>(null);

  /**
   * Clear error messages after 5 seconds
   */
  useEffect(() => {
    if (state.error) {
      const timeout = setTimeout(() => {
        setState((prev) => ({ ...prev, error: null }));
      }, 5000);
      setErrorTimeout(timeout);
      return () => clearTimeout(timeout);
    }
  }, [state.error]);

  /**
   * Request password reset token
   */
  const requestReset = useCallback(async (email: string) => {
    setState((prev) => ({ ...prev, loading: true, error: null }));

    try {
      console.log('[usePasswordReset] Requesting reset token');

      const response = await passwordResetService.requestResetToken(email);

      if (response.success) {
        setState((prev) => ({
          ...prev,
          step: 'check-email',
          email,
          loading: false,
        }));
      } else {
        setState((prev) => ({
          ...prev,
          error: response.message,
          loading: false,
        }));
      }
    } catch (error: any) {
      console.error('[usePasswordReset] Error:', error);
      setState((prev) => ({
        ...prev,
        error: error.message || 'Failed to request password reset',
        loading: false,
      }));
    }
  }, []);

  /**
   * Reset password with token
   */
  const resetPassword = useCallback(
    async (token: string, password: string, confirmPassword: string) => {
      setState((prev) => ({ ...prev, loading: true, error: null }));

      try {
        console.log('[usePasswordReset] Resetting password');

        const response = await passwordResetService.resetPassword(token, password, confirmPassword);

        if (response.success) {
          setState((prev) => ({
            ...prev,
            step: 'success',
            loading: false,
            message: response.message,
          }));
        } else {
          setState((prev) => ({
            ...prev,
            error: response.message,
            loading: false,
          }));
        }
      } catch (error: any) {
        console.error('[usePasswordReset] Error:', error);
        setState((prev) => ({
          ...prev,
          error: error.message || 'Failed to reset password',
          loading: false,
        }));
      }
    },
    []
  );

  /**
   * Go back to previous step
   */
  const goBack = useCallback(() => {
    setState((prev) => ({
      ...prev,
      step: prev.step === 'check-email' ? 'email' : 'email',
      error: null,
    }));
  }, []);

  /**
   * Clear errors manually
   */
  const clearError = useCallback(() => {
    setState((prev) => ({ ...prev, error: null }));
  }, []);

  /**
   * Reset to initial state
   */
  const reset = useCallback(() => {
    setState({
      step: 'email',
      loading: false,
      error: null,
    });
  }, []);

  return {
    state,
    requestReset,
    resetPassword,
    goBack,
    clearError,
    reset,
  };
}

export default usePasswordReset;
