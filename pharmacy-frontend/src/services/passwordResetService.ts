import apiClient from './api';
import type {
  PasswordResetRequest,
  PasswordResetResponse,
  PasswordResetConfirmRequest,
  TokenValidationResponse,
} from '../types/PasswordReset';

const ENDPOINT = '/password-reset';

/**
 * Request a password reset token for the given email
 */
export async function requestResetToken(email: string): Promise<PasswordResetResponse> {
  try {
    console.log('[PasswordResetService] Requesting reset token for:', email);

    const response = await apiClient.post<{ data: PasswordResetResponse }>(
      `${ENDPOINT}/request-token`,
      {},
      {
        params: { email },
      }
    );

    console.log('[PasswordResetService] Reset token requested successfully');
    return response.data.data;
  } catch (error: any) {
    console.error('[PasswordResetService] Error requesting reset token:', error);
    throw new Error(error.response?.data?.message || 'Failed to request password reset token');
  }
}

/**
 * Validate a reset token
 */
export async function validateToken(token: string): Promise<TokenValidationResponse> {
  try {
    console.log('[PasswordResetService] Validating token');

    const response = await apiClient.post<{ data: TokenValidationResponse }>(
      `${ENDPOINT}/validate-token`,
      { token }
    );

    console.log('[PasswordResetService] Token validated successfully');
    return response.data.data;
  } catch (error: any) {
    console.error('[PasswordResetService] Error validating token:', error);
    throw new Error(error.response?.data?.message || 'Failed to validate reset token');
  }
}

/**
 * Reset password with token
 */
export async function resetPassword(
  token: string,
  newPassword: string,
  confirmPassword: string
): Promise<PasswordResetResponse> {
  try {
    console.log('[PasswordResetService] Resetting password');

    const request: PasswordResetConfirmRequest = {
      token,
      newPassword,
      passwordConfirm: confirmPassword,
    };

    const response = await apiClient.post<{ data: PasswordResetResponse }>(
      `${ENDPOINT}/reset`,
      request
    );

    console.log('[PasswordResetService] Password reset successfully');
    return response.data.data;
  } catch (error: any) {
    console.error('[PasswordResetService] Error resetting password:', error);
    throw new Error(error.response?.data?.message || 'Failed to reset password');
  }
}

/**
 * Check if a token is valid (GET endpoint)
 */
export async function checkTokenValidity(token: string): Promise<TokenValidationResponse> {
  try {
    console.log('[PasswordResetService] Checking token validity');

    const response = await apiClient.get<{ data: TokenValidationResponse }>(
      `${ENDPOINT}/token/${token}/valid`
    );

    console.log('[PasswordResetService] Token validity checked successfully');
    return response.data.data;
  } catch (error: any) {
    console.error('[PasswordResetService] Error checking token validity:', error);
    // Return invalid response instead of throwing, since invalid tokens are expected
    return { valid: false };
  }
}

export default {
  requestResetToken,
  validateToken,
  resetPassword,
  checkTokenValidity,
};
