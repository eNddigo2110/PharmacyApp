import { useEffect } from 'react';
import React from 'react';
import { useSearchParams, useNavigate, Link } from 'react-router-dom';
import { CheckCircle, AlertCircle, Loader } from 'lucide-react';
import usePasswordReset from '../hooks/usePasswordReset';
import PasswordResetForm from '../components/PasswordResetForm';
import passwordResetService from '../services/passwordResetService';

export default function ResetPassword() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const token = searchParams.get('token');
  const { state, resetPassword } = usePasswordReset();

  const [validationState, setValidationState] = React.useState<
    'loading' | 'valid' | 'invalid' | 'confirmed'
  >('loading');
  const [userEmail, setUserEmail] = React.useState('');

  // Validate token on mount
  useEffect(() => {
    if (!token) {
      setValidationState('invalid');
      return;
    }

    const validateToken = async () => {
      try {
        console.log('[ResetPassword] Validating token');
        setValidationState('loading');

        const result = await passwordResetService.checkTokenValidity(token);

        if (result.valid) {
          setUserEmail(result.email || '');
          setValidationState('valid');
        } else {
          setValidationState('invalid');
        }
      } catch (error) {
        console.error('[ResetPassword] Token validation error:', error);
        setValidationState('invalid');
      }
    };

    validateToken();
  }, [token]);

  const handleSubmit = async (password: string, confirmPassword: string) => {
    if (!token) return;
    await resetPassword(token, password, confirmPassword);
  };

  // Redirect to login after success
  useEffect(() => {
    if (state.step === 'success') {
      const timeout = setTimeout(() => {
        navigate('/login', { replace: true });
      }, 3000);
      return () => clearTimeout(timeout);
    }
  }, [state.step, navigate]);

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-50 flex items-center justify-center p-4">
      <div className="w-full max-w-md">
        {/* Loading State */}
        {validationState === 'loading' && (
          <div className="bg-white rounded-lg shadow-lg p-8 text-center">
            <Loader className="w-12 h-12 text-blue-600 animate-spin mx-auto mb-4" />
            <p className="text-gray-600">Validating your reset link...</p>
          </div>
        )}

        {/* Invalid Token */}
        {validationState === 'invalid' && (
          <div className="bg-white rounded-lg shadow-lg p-8">
            <div className="text-center">
              <AlertCircle className="w-12 h-12 text-red-600 mx-auto mb-4" />
              <h1 className="text-2xl font-bold text-gray-900 mb-2">Invalid Reset Link</h1>
              <p className="text-gray-600 mb-6">
                {!token
                  ? 'No reset token was provided. Please request a new password reset link.'
                  : 'This reset link is invalid or has expired. Please request a new password reset link.'}
              </p>

              <Link
                to="/forgot-password"
                className="inline-block bg-blue-600 text-white py-2 px-6 rounded-lg font-medium hover:bg-blue-700 transition mb-3"
              >
                Request New Reset Link
              </Link>

              <div className="pt-4 border-t border-gray-200 mt-4">
                <Link
                  to="/login"
                  className="text-blue-600 hover:text-blue-700 text-sm font-medium"
                >
                  Back to Login
                </Link>
              </div>
            </div>
          </div>
        )}

        {/* Valid Token - Reset Form */}
        {validationState === 'valid' && state.step !== 'success' && (
          <div className="bg-white rounded-lg shadow-lg p-8">
            <h1 className="text-3xl font-bold text-gray-900 mb-1">Reset Password</h1>
            <p className="text-gray-600 mb-6">For: {userEmail}</p>

            <PasswordResetForm
              onSubmit={handleSubmit}
              loading={state.loading}
              error={state.error}
            />
          </div>
        )}

        {/* Success State */}
        {state.step === 'success' && (
          <div className="bg-white rounded-lg shadow-lg p-8">
            <div className="text-center">
              <CheckCircle className="w-12 h-12 text-green-600 mx-auto mb-4" />
              <h1 className="text-2xl font-bold text-gray-900 mb-2">Password Reset Successful!</h1>
              <p className="text-gray-600 mb-6">
                Your password has been successfully reset. You can now sign in with your new password.
              </p>

              <div className="bg-blue-50 border border-blue-200 rounded-lg p-4 mb-6">
                <p className="text-sm text-blue-900">
                  Redirecting to login page in a moment... or
                </p>
              </div>

              <Link
                to="/login"
                className="inline-block bg-blue-600 text-white py-2 px-6 rounded-lg font-medium hover:bg-blue-700 transition"
              >
                Go to Login Now
              </Link>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
