import { useState, useEffect } from 'react';
import { Eye, EyeOff } from 'lucide-react';
import {
  validatePassword,
  validatePasswordMatch,
  calculatePasswordStrength,
  getStrengthColorClass,
  getStrengthTextColorClass,
} from '../utils/passwordValidator';

interface PasswordResetFormProps {
  onSubmit: (password: string, confirmPassword: string) => void;
  loading?: boolean;
  error?: string | null;
}

export default function PasswordResetForm({
  onSubmit,
  loading = false,
  error = null,
}: PasswordResetFormProps) {
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [passwordError, setPasswordError] = useState<string | null>(null);
  const [confirmError, setConfirmError] = useState<string | null>(null);
  const [passwordStrength, setPasswordStrength] = useState(
    calculatePasswordStrength('')
  );
  const [isDirty, setIsDirty] = useState(false);

  // Calculate password strength when password changes
  useEffect(() => {
    setPasswordStrength(calculatePasswordStrength(password));

    if (isDirty && password) {
      const validation = validatePassword(password);
      if (!validation.valid) {
        setPasswordError(validation.errors[0]);
      } else {
        setPasswordError(null);
      }
    }
  }, [password, isDirty]);

  // Validate password match when confirm password changes
  useEffect(() => {
    if (isDirty && confirmPassword && password) {
      const validation = validatePasswordMatch(password, confirmPassword);
      if (!validation.valid) {
        setConfirmError(validation.error || null);
      } else {
        setConfirmError(null);
      }
    }
  }, [confirmPassword, password, isDirty]);

  const handlePasswordChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setPassword(e.target.value);
    if (!isDirty) setIsDirty(true);
  };

  const handleConfirmPasswordChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setConfirmPassword(e.target.value);
    if (!isDirty) setIsDirty(true);
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();

    // Validate
    const passwordValidation = validatePassword(password);
    const matchValidation = validatePasswordMatch(password, confirmPassword);

    if (!passwordValidation.valid) {
      setPasswordError(passwordValidation.errors[0]);
      return;
    }

    if (!matchValidation.valid) {
      setConfirmError(matchValidation.error || null);
      return;
    }

    // Submit
    onSubmit(password, confirmPassword);
  };

  const isFormValid =
    password &&
    confirmPassword &&
    !passwordError &&
    !confirmError &&
    passwordStrength.score >= 3;

  return (
    <form onSubmit={handleSubmit} className="space-y-6">
      {error && (
        <div className="p-4 bg-red-50 border border-red-200 rounded-lg">
          <p className="text-sm text-red-700">{error}</p>
        </div>
      )}

      {/* Password Field */}
      <div>
        <label htmlFor="password" className="block text-sm font-medium text-gray-700 mb-2">
          New Password
        </label>
        <div className="relative">
          <input
            id="password"
            type={showPassword ? 'text' : 'password'}
            value={password}
            onChange={handlePasswordChange}
            onBlur={() => setIsDirty(true)}
            className={`w-full px-4 py-2 border rounded-lg focus:ring-2 focus:ring-offset-0 outline-none transition ${
              passwordError ? 'border-red-500 focus:ring-red-500' : 'border-gray-300 focus:ring-blue-500'
            }`}
            placeholder="Enter new password"
            disabled={loading}
          />
          <button
            type="button"
            onClick={() => setShowPassword(!showPassword)}
            className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-500 hover:text-gray-700"
            disabled={loading}
          >
            {showPassword ? <EyeOff size={20} /> : <Eye size={20} />}
          </button>
        </div>

        {/* Password Strength Indicator */}
        {password && (
          <div className="mt-3">
            <div className="flex items-center justify-between mb-1">
              <span className="text-xs font-medium text-gray-600">Strength</span>
              <span className={`text-xs font-medium ${getStrengthTextColorClass(passwordStrength.color)}`}>
                {passwordStrength.label}
              </span>
            </div>
            <div className="w-full bg-gray-200 rounded-full h-2 overflow-hidden">
              <div
                className={`h-full transition-all duration-300 ${getStrengthColorClass(
                  passwordStrength.color
                )}`}
                style={{ width: `${(passwordStrength.score + 1) * 20}%` }}
              />
            </div>

            {/* Password Feedback */}
            {passwordStrength.feedback.length > 0 && (
              <ul className="mt-2 space-y-1">
                {passwordStrength.feedback.map((item, index) => (
                  <li key={index} className="text-xs text-gray-600">
                    • {item}
                  </li>
                ))}
              </ul>
            )}
          </div>
        )}

        {passwordError && (
          <p className="mt-1 text-sm text-red-600">{passwordError}</p>
        )}
      </div>

      {/* Confirm Password Field */}
      <div>
        <label htmlFor="confirmPassword" className="block text-sm font-medium text-gray-700 mb-2">
          Confirm Password
        </label>
        <div className="relative">
          <input
            id="confirmPassword"
            type={showConfirmPassword ? 'text' : 'password'}
            value={confirmPassword}
            onChange={handleConfirmPasswordChange}
            onBlur={() => setIsDirty(true)}
            className={`w-full px-4 py-2 border rounded-lg focus:ring-2 focus:ring-offset-0 outline-none transition ${
              confirmError ? 'border-red-500 focus:ring-red-500' : 'border-gray-300 focus:ring-blue-500'
            }`}
            placeholder="Confirm new password"
            disabled={loading}
          />
          <button
            type="button"
            onClick={() => setShowConfirmPassword(!showConfirmPassword)}
            className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-500 hover:text-gray-700"
            disabled={loading}
          >
            {showConfirmPassword ? <EyeOff size={20} /> : <Eye size={20} />}
          </button>
        </div>

        {confirmError && (
          <p className="mt-1 text-sm text-red-600">{confirmError}</p>
        )}

        {/* Match Indicator */}
        {confirmPassword && password && !confirmError && (
          <p className="mt-1 text-sm text-green-600">✓ Passwords match</p>
        )}
      </div>

      {/* Submit Button */}
      <button
        type="submit"
        disabled={!isFormValid || loading}
        className={`w-full py-2 px-4 rounded-lg font-medium transition ${
          isFormValid && !loading
            ? 'bg-blue-600 text-white hover:bg-blue-700 cursor-pointer'
            : 'bg-gray-200 text-gray-500 cursor-not-allowed'
        }`}
      >
        {loading ? (
          <>
            <span className="inline-block animate-spin mr-2">◌</span>
            Resetting Password...
          </>
        ) : (
          'Reset Password'
        )}
      </button>

      {/* Requirements */}
      <div className="p-3 bg-blue-50 border border-blue-200 rounded-lg">
        <p className="text-xs font-medium text-blue-900 mb-2">Password Requirements:</p>
        <ul className="text-xs text-blue-800 space-y-1">
          <li>• Minimum 8 characters</li>
          <li>• At least 1 uppercase letter (A-Z)</li>
          <li>• At least 1 lowercase letter (a-z)</li>
          <li>• At least 1 number (0-9)</li>
          <li>• At least 1 special character (!@#$%^&*...)</li>
        </ul>
      </div>
    </form>
  );
}
