import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { ArrowLeft, Check } from 'lucide-react';
import usePasswordReset from '../hooks/usePasswordReset';

export default function ForgotPassword() {
  const [email, setEmail] = useState('');
  const [emailError, setEmailError] = useState('');
  const [countdown, setCountdown] = useState(300); // 5 minutes
  const navigate = useNavigate();
  const { state, requestReset, goBack } = usePasswordReset();

  const validateEmail = (email: string): boolean => {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setEmailError('');

    if (!email) {
      setEmailError('Email is required');
      return;
    }

    if (!validateEmail(email)) {
      setEmailError('Please enter a valid email address');
      return;
    }

    await requestReset(email);
  };

  const handleResendEmail = async () => {
    if (state.email) {
      setCountdown(300);
      await requestReset(state.email);
    }
  };

  // Format countdown timer
  const formatTime = (seconds: number) => {
    const m = Math.floor(seconds / 60);
    const s = seconds % 60;
    return `${m}:${s.toString().padStart(2, '0')}`;
  };

  // Update countdown
  if (state.step === 'check-email' && countdown > 0) {
    setTimeout(() => setCountdown(countdown - 1), 1000);
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-50 flex items-center justify-center p-4">
      <div className="w-full max-w-md">
        {/* Step 1: Enter Email */}
        {state.step === 'email' && (
          <div className="bg-white rounded-lg shadow-lg p-8">
            <h1 className="text-3xl font-bold text-gray-900 mb-2">Forgot Password?</h1>
            <p className="text-gray-600 mb-6">
              No worries! We'll send you a link to reset your password.
            </p>

            <form onSubmit={handleSubmit} className="space-y-4">
              {/* Error Message */}
              {(emailError || state.error) && (
                <div className="p-3 bg-red-50 border border-red-200 rounded-lg">
                  <p className="text-sm text-red-700">{emailError || state.error}</p>
                </div>
              )}

              {/* Email Input */}
              <div>
                <label htmlFor="email" className="block text-sm font-medium text-gray-700 mb-1">
                  Email Address
                </label>
                <input
                  id="email"
                  type="email"
                  value={email}
                  onChange={(e) => {
                    setEmail(e.target.value);
                    if (emailError) setEmailError('');
                  }}
                  className={`w-full px-4 py-2 border rounded-lg focus:ring-2 focus:ring-offset-0 outline-none transition ${
                    emailError ? 'border-red-500 focus:ring-red-500' : 'border-gray-300 focus:ring-blue-500'
                  }`}
                  placeholder="you@example.com"
                  disabled={state.loading}
                />
              </div>

              {/* Submit Button */}
              <button
                type="submit"
                disabled={state.loading || !email}
                className="w-full bg-blue-600 text-white py-2 rounded-lg font-medium hover:bg-blue-700 transition disabled:opacity-50 disabled:cursor-not-allowed"
              >
                {state.loading ? (
                  <>
                    <span className="inline-block animate-spin mr-2">◌</span>
                    Sending...
                  </>
                ) : (
                  'Send Reset Link'
                )}
              </button>
            </form>

            {/* Back to Login */}
            <div className="mt-6 pt-6 border-t border-gray-200">
              <Link
                to="/login"
                className="flex items-center justify-center text-blue-600 hover:text-blue-700 text-sm font-medium"
              >
                <ArrowLeft size={16} className="mr-2" />
                Back to Login
              </Link>
            </div>
          </div>
        )}

        {/* Step 2: Check Email */}
        {state.step === 'check-email' && (
          <div className="bg-white rounded-lg shadow-lg p-8">
            <div className="text-center mb-6">
              <div className="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4">
                <Check className="w-8 h-8 text-green-600" />
              </div>
              <h1 className="text-3xl font-bold text-gray-900 mb-2">Check Your Email</h1>
              <p className="text-gray-600">
                We've sent a password reset link to{' '}
                <span className="font-medium text-gray-900">{state.email}</span>
              </p>
            </div>

            {/* Instructions */}
            <div className="bg-blue-50 border border-blue-200 rounded-lg p-4 mb-6">
              <ol className="text-sm text-gray-700 space-y-2">
                <li>1. Check your email (including spam folder)</li>
                <li>2. Click the "Reset Password" link</li>
                <li>3. Enter your new password</li>
                <li>4. Sign in with your new password</li>
              </ol>
            </div>

            {/* Countdown Info */}
            {countdown > 0 && (
              <p className="text-sm text-gray-600 mb-4 text-center">
                Link expires in <span className="font-medium">{formatTime(countdown)}</span>
              </p>
            )}

            {/* Resend Button */}
            <button
              onClick={handleResendEmail}
              disabled={state.loading || countdown > 270}
              className="w-full mb-4 bg-white border border-gray-300 text-gray-700 py-2 rounded-lg font-medium hover:bg-gray-50 transition disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {state.loading ? (
                <>
                  <span className="inline-block animate-spin mr-2">◌</span>
                  Resending...
                </>
              ) : countdown > 270 ? (
                `Resend in ${formatTime(countdown - 270)}`
              ) : (
                'Resend Reset Link'
              )}
            </button>

            {/* Back to Login */}
            <button
              onClick={() => {
                goBack();
                setEmail('');
              }}
              className="w-full flex items-center justify-center text-blue-600 hover:text-blue-700 text-sm font-medium"
            >
              <ArrowLeft size={16} className="mr-2" />
              Back to Login
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
