export interface PasswordResetRequest {
  email: string;
}

export interface PasswordResetValidateRequest {
  token: string;
}

export interface PasswordResetConfirmRequest {
  token: string;
  newPassword: string;
  passwordConfirm: string;
}

export interface PasswordResetResponse {
  success: boolean;
  message: string;
  resetUrl?: string;
}

export interface TokenValidationResponse {
  valid: boolean;
  email?: string;
}

export interface PasswordResetState {
  step: 'email' | 'check-email' | 'reset-password' | 'success' | 'error';
  loading: boolean;
  error: string | null;
  email?: string;
  token?: string;
  message?: string;
}
