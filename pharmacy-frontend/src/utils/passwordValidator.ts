/**
 * Password strength validation utility
 */

export interface PasswordStrength {
  score: 0 | 1 | 2 | 3 | 4;
  label: 'Too Weak' | 'Weak' | 'Fair' | 'Good' | 'Strong';
  color: 'red' | 'orange' | 'yellow' | 'lime' | 'green';
  feedback: string[];
}

/**
 * Validate password meets minimum requirements
 * Requirements:
 * - Minimum 8 characters
 * - At least one uppercase letter
 * - At least one lowercase letter
 * - At least one number
 * - At least one special character
 */
export function validatePassword(password: string): {
  valid: boolean;
  errors: string[];
} {
  const errors: string[] = [];

  if (!password) {
    errors.push('Password is required');
    return { valid: false, errors };
  }

  if (password.length < 8) {
    errors.push('Password must be at least 8 characters long');
  }

  if (!/[A-Z]/.test(password)) {
    errors.push('Password must contain at least one uppercase letter');
  }

  if (!/[a-z]/.test(password)) {
    errors.push('Password must contain at least one lowercase letter');
  }

  if (!/\d/.test(password)) {
    errors.push('Password must contain at least one number');
  }

  if (!/[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>/?]/.test(password)) {
    errors.push('Password must contain at least one special character');
  }

  return {
    valid: errors.length === 0,
    errors,
  };
}

/**
 * Check if two passwords match
 */
export function validatePasswordMatch(
  password: string,
  confirmPassword: string
): {
  valid: boolean;
  error?: string;
} {
  if (password !== confirmPassword) {
    return {
      valid: false,
      error: 'Passwords do not match',
    };
  }

  return { valid: true };
}

/**
 * Calculate password strength score (0-4)
 * Used for showing strength indicator
 */
export function calculatePasswordStrength(password: string): PasswordStrength {
  if (!password) {
    return {
      score: 0,
      label: 'Too Weak',
      color: 'red',
      feedback: ['Please enter a password'],
    };
  }

  let score = 0;
  const feedback: string[] = [];

  // Length checks
  if (password.length >= 8) score++;
  if (password.length >= 12) score++;

  // Character variety checks
  const hasUppercase = /[A-Z]/.test(password);
  const hasLowercase = /[a-z]/.test(password);
  const hasNumbers = /\d/.test(password);
  const hasSymbols = /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>/?]/.test(password);

  const varietyCount = [hasUppercase, hasLowercase, hasNumbers, hasSymbols].filter(
    Boolean
  ).length;

  if (varietyCount >= 3) score++;
  if (varietyCount === 4) score++;

  // Feedback
  if (!hasUppercase) feedback.push('Add uppercase letters');
  if (!hasLowercase) feedback.push('Add lowercase letters');
  if (!hasNumbers) feedback.push('Add numbers');
  if (!hasSymbols) feedback.push('Add special characters');

  // Determine label and color
  let label: PasswordStrength['label'] = 'Too Weak';
  let color: PasswordStrength['color'] = 'red';

  if (score === 0) {
    label = 'Too Weak';
    color = 'red';
  } else if (score === 1) {
    label = 'Weak';
    color = 'orange';
  } else if (score === 2) {
    label = 'Fair';
    color = 'yellow';
  } else if (score === 3) {
    label = 'Good';
    color = 'lime';
  } else {
    label = 'Strong';
    color = 'green';
  }

  return {
    score: score as 0 | 1 | 2 | 3 | 4,
    label,
    color,
    feedback,
  };
}

/**
 * Get color class for Tailwind based on strength color
 */
export function getStrengthColorClass(color: string): string {
  const colorMap: Record<string, string> = {
    red: 'bg-red-500',
    orange: 'bg-orange-500',
    yellow: 'bg-yellow-500',
    lime: 'bg-lime-500',
    green: 'bg-green-500',
  };
  return colorMap[color] || 'bg-gray-300';
}

/**
 * Get text color class for Tailwind based on strength color
 */
export function getStrengthTextColorClass(color: string): string {
  const colorMap: Record<string, string> = {
    red: 'text-red-600',
    orange: 'text-orange-600',
    yellow: 'text-yellow-600',
    lime: 'text-lime-600',
    green: 'text-green-600',
  };
  return colorMap[color] || 'text-gray-600';
}
