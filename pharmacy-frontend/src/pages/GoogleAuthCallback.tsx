/**
 * Google OAuth2 Callback Handler Page
 * Processes OAuth2 authorization code and exchanges it for JWT tokens.
 */

import { useEffect, useState, useRef } from 'react'
import { useNavigate, useLocation } from 'react-router-dom'
import { useAuthStore } from '../stores/authStore'
import googleOAuth2Service from '../services/googleOAuth2Service'

/**
 * GoogleAuthCallback Component
 * Handles OAuth2 callback from Google.
 * Processes authorization code and exchanges for JWT tokens.
 * Redirects to dashboard on success or login page on error.
 */
export default function GoogleAuthCallback() {
  const [isProcessing, setIsProcessing] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [showLinkForm, setShowLinkForm] = useState(false)
  const [linkEmail, setLinkEmail] = useState('')
  const [linkPassword, setLinkPassword] = useState('')
  const [isLinking, setIsLinking] = useState(false)

  const navigate = useNavigate()
  const location = useLocation()
  const authStore = useAuthStore()
  const hasProcessedRef = useRef(false)

  useEffect(() => {
    // Prevent processing the same callback multiple times
    if (hasProcessedRef.current) {
      return
    }
    hasProcessedRef.current = true

    const processOAuthCallback = async () => {
      try {
        setIsProcessing(true)
        setError(null)

        const params = new URLSearchParams(location.search)
        const code = params.get('code')
        const state = params.get('state')
        const oauthError = params.get('error')
        const errorDescription = params.get('error_description')

        // Check for OAuth errors from Google
        if (oauthError) {
          throw new Error(`Google OAuth error: ${oauthError} - ${errorDescription || 'Unknown error'}`)
        }

        if (!code) {
          throw new Error('Authorization code not found. Please try signing in again.')
        }

        // Verify state token for CSRF protection
        const savedState = sessionStorage.getItem('oauth_state')
        if (state && savedState && state !== savedState) {
          throw new Error('State token mismatch - possible CSRF attack detected')
        }

        // Exchange authorization code for JWT tokens
        console.log('Exchanging authorization code for tokens...')
        const tokenResponse = await googleOAuth2Service.exchangeCodeForToken(code)

        // Check if account requires admin approval (only check for truly new accounts)
        // If account exists in database with PENDING status, that means it was already processed
        // and the admin can approve or reject it. Don't prevent login based on PENDING status
        // since the user/admin may have already changed this in the database
        if (tokenResponse.status === 'PENDING' && tokenResponse.isNewUser !== true) {
          // Only show pending message for truly new users, not for existing accounts
          // that happen to still have PENDING status in the response
          console.debug('User has PENDING status but is not new, allowing login...')
        }

        // For existing users, they should be able to log in regardless of status
        // The admin can manage user statuses in the admin panel
        if (tokenResponse.status === 'PENDING' && tokenResponse.isNewUser === true) {
          setError(
            'Your account has been created but is pending admin approval. ' +
              'Please wait for an administrator to review your registration.'
          )
          setIsProcessing(false)

          // Redirect to login after showing message
          setTimeout(() => {
            navigate('/login', {
              replace: true,
              state: {
                message:
                  'Registration successful! Waiting for admin approval.',
                isPending: true,
              },
            })
          }, 5000)
          return
        }

        // Store authentication tokens and user info FIRST
        authStore.login(tokenResponse.accessToken, {
          id: tokenResponse.userId,
          email: tokenResponse.email,
          firstname: tokenResponse.firstname,
          lastname: tokenResponse.lastname,
          role: tokenResponse.role as 'ADMIN' | 'PHARMACIST' | 'WAREHOUSE_MANAGER' | 'CUSTOMER',
        })

        // Small delay to ensure auth state is updated before navigation
        await new Promise((resolve) => setTimeout(resolve, 100))

        // Special handling for new users
        if (tokenResponse.isNewUser) {
          console.info('New user created via Google OAuth')
          // Redirect to profile completion or dashboard
          navigate('/', {
            replace: true,
            state: {
              message: 'Welcome! Your account has been created.',
              isNewOAuthUser: true,
            },
          })
        } else {
          // Redirect to dashboard or return URL
          const returnUrl = sessionStorage.getItem('oauth_return_url') || '/'
          navigate(returnUrl, { replace: true })
        }

        setIsProcessing(false)
      } catch (err) {
        const errorMessage = err instanceof Error ? err.message : 'OAuth authentication failed'
        console.error('OAuth callback error:', err)
        setError(errorMessage)
        setIsProcessing(false)
      }
    }

    processOAuthCallback()
  }, [location.search, authStore, navigate])

  /**
   * Handle account linking form submission.
   * User provides existing credentials to link with Google account.
   */
  const handleLinkAccount = async (e: React.FormEvent) => {
    e.preventDefault()

    if (!linkEmail || !linkPassword) {
      setError('Email and password are required')
      return
    }

    try {
      setIsLinking(true)
      setError(null)

      const params = new URLSearchParams(location.search)
      const code = params.get('code')

      if (!code) {
        throw new Error('Authorization code not found')
      }

      // Link Google account to existing pharmacy account
      const tokenResponse = await googleOAuth2Service.linkGoogleAccount(
        code,
        linkEmail,
        linkPassword
      )

      // Store authentication
      authStore.login(tokenResponse.accessToken, {
        id: tokenResponse.userId,
        email: tokenResponse.email,
        firstname: tokenResponse.firstname,
        lastname: tokenResponse.lastname,
        role: tokenResponse.role as 'ADMIN' | 'PHARMACIST' | 'WAREHOUSE_MANAGER' | 'CUSTOMER',
      })

      // Redirect to dashboard
      navigate('/', {
        state: {
          message: 'Google account linked successfully!',
        },
      })
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to link account'
      setError(errorMessage)
      console.error('Account linking error:', err)
    } finally {
      setIsLinking(false)
    }
  }

  if (isProcessing) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-600 to-blue-800 flex items-center justify-center px-4">
        <div className="bg-white rounded-lg shadow-xl p-8 max-w-md text-center">
          <div className="flex justify-center mb-6">
            <div className="animate-spin rounded-full h-12 w-12 border-4 border-gray-300 border-t-blue-600" />
          </div>
          <h2 className="text-xl font-semibold text-gray-900 mb-2">Signing you in...</h2>
          <p className="text-gray-600">Please wait while we verify your credentials.</p>
        </div>
      </div>
    )
  }

  if (error && !showLinkForm) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-600 to-blue-800 flex items-center justify-center px-4">
        <div className="bg-white rounded-lg shadow-xl p-8 max-w-md">
          <div className="flex justify-center mb-4">
            <div className="flex-shrink-0 flex items-center justify-center h-12 w-12 rounded-full bg-red-100">
              <svg
                className="h-6 w-6 text-red-600"
                fill="none"
                viewBox="0 0 24 24"
                strokeWidth={2}
                stroke="currentColor"
              >
                <path strokeLinecap="round" strokeLinejoin="round" d="M6 18L18 6M6 6l12 12" />
              </svg>
            </div>
          </div>
          <h2 className="text-xl font-semibold text-gray-900 mb-2 text-center">
            Authentication Error
          </h2>
          <p className="text-red-600 text-sm mb-4 text-center">{error}</p>

          <button
            onClick={() => setShowLinkForm(true)}
            className="w-full mb-2 inline-flex justify-center py-2 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-blue-600 hover:bg-blue-700"
          >
            Link Existing Account
          </button>

          <button
            onClick={() => navigate('/login')}
            className="w-full inline-flex justify-center py-2 px-4 border border-gray-300 rounded-md shadow-sm text-sm font-medium text-gray-700 bg-white hover:bg-gray-50"
          >
            Back to Login
          </button>
        </div>
      </div>
    )
  }

  if (showLinkForm) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-600 to-blue-800 flex items-center justify-center px-4">
        <div className="bg-white rounded-lg shadow-xl p-8 max-w-md w-full">
          <h2 className="text-2xl font-bold text-gray-900 mb-6">Link Existing Account</h2>

          {error && (
            <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
              {error}
            </div>
          )}

          <p className="text-gray-600 mb-6 text-sm">
            Enter your existing pharmacy account credentials to link with your Google account.
          </p>

          <form onSubmit={handleLinkAccount} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Email</label>
              <input
                type="email"
                value={linkEmail}
                onChange={(e) => setLinkEmail(e.target.value)}
                placeholder="your@email.com"
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-600 focus:border-transparent outline-none"
                required
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Password</label>
              <input
                type="password"
                value={linkPassword}
                onChange={(e) => setLinkPassword(e.target.value)}
                placeholder="Your password"
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-600 focus:border-transparent outline-none"
                required
              />
            </div>

            <button
              type="submit"
              disabled={isLinking}
              className="w-full bg-blue-600 text-white py-2 rounded-lg font-semibold hover:bg-blue-700 disabled:opacity-70 disabled:cursor-not-allowed transition-colors"
            >
              {isLinking ? 'Linking...' : 'Link Accounts'}
            </button>

            <button
              type="button"
              onClick={() => setShowLinkForm(false)}
              className="w-full border border-gray-300 text-gray-700 py-2 rounded-lg font-semibold hover:bg-gray-50 transition-colors"
            >
              Cancel
            </button>
          </form>
        </div>
      </div>
    )
  }

  return null
}
