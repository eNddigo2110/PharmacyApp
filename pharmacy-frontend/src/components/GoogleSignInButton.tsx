/**
 * GoogleSignInButton Component
 * Material Design Google Sign-In button with loading state and error handling.
 */

import React, { memo } from 'react'

interface GoogleSignInButtonProps {
  /**
   * Called when user clicks the sign-in button.
   */
  onClick: () => Promise<void>

  /**
   * Whether the button is in loading state.
   * Shows spinner and disables interaction.
   */
  isLoading?: boolean

  /**
   * Whether the button is disabled.
   */
  isDisabled?: boolean

  /**
   * Custom button text.
   * @default "Sign in with Google"
   */
  text?: string

  /**
   * Button variant/style.
   * @default "primary"
   */
  variant?: 'primary' | 'secondary' | 'outline'

  /**
   * CSS class names to apply.
   */
  className?: string

  /**
   * Show full width button.
   */
  fullWidth?: boolean
}

/**
 * Google Sign-In Button Component
 * Follows Material Design guidelines with Google branding.
 * Shows loading spinner during authentication.
 */
export const GoogleSignInButton = memo(
  React.forwardRef<HTMLButtonElement, GoogleSignInButtonProps>(
    (
      {
        onClick,
        isLoading = false,
        isDisabled = false,
        text = 'Sign in with Google',
        variant = 'primary',
        className = '',
        fullWidth = true,
      },
      ref
    ) => {
      const handleClick = async (e: React.MouseEvent<HTMLButtonElement>) => {
        e.preventDefault()
        try {
          await onClick()
        } catch (error) {
          console.error('Google sign-in error:', error)
          // Error handling is done at parent level through props
        }
      }

      // Base button classes
      const baseClasses =
        'flex items-center justify-center gap-3 px-6 py-3 rounded-lg font-semibold transition-all duration-200'

      // Variant-specific classes
      const variantClasses =
        variant === 'primary'
          ? 'bg-white text-gray-900 border border-gray-300 hover:bg-gray-50 shadow-md hover:shadow-lg'
          : variant === 'secondary'
            ? 'bg-blue-600 text-white hover:bg-blue-700'
            : 'border-2 border-blue-600 text-blue-600 hover:bg-blue-50'

      // Disabled/loading state classes
      const stateClasses =
        isLoading || isDisabled
          ? 'opacity-70 cursor-not-allowed'
          : 'cursor-pointer active:scale-95'

      const widthClass = fullWidth ? 'w-full' : ''

      const buttonClasses = `${baseClasses} ${variantClasses} ${stateClasses} ${widthClass} ${className}`

      return (
        <button
          ref={ref}
          onClick={handleClick}
          disabled={isLoading || isDisabled}
          className={buttonClasses}
          aria-label={text}
          type="button"
        >
          {/* Google Logo SVG */}
          {!isLoading && (
            <svg
              className="w-5 h-5"
              viewBox="0 0 24 24"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
            >
              <g clipPath="url(#clip0_1_1)">
                <path
                  d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"
                  fill="#4285F4"
                />
                <path
                  d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"
                  fill="#34A853"
                />
                <path
                  d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z"
                  fill="#FBBC05"
                />
                <path
                  d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"
                  fill="#EA4335"
                />
                <path d="M1 1h22v22H1z" fill="none" />
              </g>
              <defs>
                <clipPath id="clip0_1_1">
                  <path d="M1 1h22v22H1z" fill="white" />
                </clipPath>
              </defs>
            </svg>
          )}

          {/* Loading Spinner */}
          {isLoading && (
            <div className="w-5 h-5 animate-spin">
              <svg
                className="w-full h-full"
                xmlns="http://www.w3.org/2000/svg"
                fill="none"
                viewBox="0 0 24 24"
              >
                <circle
                  className="opacity-25"
                  cx="12"
                  cy="12"
                  r="10"
                  stroke="currentColor"
                  strokeWidth="4"
                />
                <path
                  className="opacity-75"
                  fill="currentColor"
                  d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"
                />
              </svg>
            </div>
          )}

          {/* Button Text */}
          <span>{isLoading ? 'Signing in...' : text}</span>
        </button>
      )
    }
  )
)

GoogleSignInButton.displayName = 'GoogleSignInButton'

export default GoogleSignInButton
