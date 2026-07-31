/**
 * useGoogleAuth Hook
 * React hook for Google OAuth2 authentication.
 * Manages OAuth flow state and provides authentication methods.
 */

import { useState, useCallback, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuthStore } from '../stores/authStore'
import googleOAuth2Service, { GoogleTokenResponse, GoogleOAuth2User } from '../services/googleOAuth2Service'

export interface UseGoogleAuthState {
  isLoading: boolean
  user: GoogleOAuth2User | null
  error: string | null
  isInitialized: boolean
}

export interface UseGoogleAuthMethods {
  loginWithGoogle: () => Promise<void>
  linkGoogleAccount: (email: string, password: string) => Promise<void>
  logout: () => void
  clearError: () => void
}

/**
 * Hook for managing Google OAuth2 authentication.
 * Handles login, account linking, and error states.
 *
 * @returns state and methods for Google OAuth authentication
 */
export function useGoogleAuth(): UseGoogleAuthState & UseGoogleAuthMethods {
  const [isLoading, setIsLoading] = useState(false)
  const [user, setUser] = useState<GoogleOAuth2User | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [isInitialized, setIsInitialized] = useState(false)

  const navigate = useNavigate()
  const authStore = useAuthStore()

  /**
   * Initialize Google OAuth2 service on component mount.
   */
  useEffect(() => {
    try {
      googleOAuth2Service.initialize()
      setIsInitialized(true)
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to initialize Google OAuth'
      setError(errorMessage)
      console.error('Google OAuth initialization failed:', err)
    }
  }, [])

  /**
   * Initiate Google OAuth2 login flow.
   * Redirects user to Google consent screen.
   */
  const loginWithGoogle = useCallback(async () => {
    try {
      setError(null)
      setIsLoading(true)

      if (!isInitialized) {
        throw new Error('Google OAuth service not initialized')
      }

      // Start PKCE-protected authorization code flow
      await googleOAuth2Service.requestAuthorizationCode(true)
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to initiate Google login'
      setError(errorMessage)
      setIsLoading(false)
      console.error('Google login error:', err)
    }
  }, [isInitialized])

  /**
   * Exchange authorization code for JWT tokens.
   * Call this from the OAuth callback handler.
   *
   * @param code authorization code from Google
   * @returns token response with user info
   */
  const handleAuthorizationCode = useCallback(
    async (code: string): Promise<GoogleTokenResponse> => {
      try {
        setError(null)
        setIsLoading(true)

        // Exchange code for JWT tokens
        const tokenResponse = await googleOAuth2Service.exchangeCodeForToken(code)

        // Check if account requires admin approval
        if (tokenResponse.status === 'PENDING') {
          setError('Account pending admin approval. Please wait for administrator review.')
          setIsLoading(false)
          throw new Error('ACCOUNT_PENDING_APPROVAL')
        }

        // Store authentication
        authStore.login(tokenResponse.accessToken, {
          id: tokenResponse.userId,
          email: tokenResponse.email,
          firstname: tokenResponse.firstname,
          lastname: tokenResponse.lastname,
          role: tokenResponse.role as 'ADMIN' | 'PHARMACIST' | 'WAREHOUSE_MANAGER' | 'CUSTOMER',
        })

        setUser({
          userId: tokenResponse.userId,
          email: tokenResponse.email,
          firstname: tokenResponse.firstname,
          lastname: tokenResponse.lastname,
          role: tokenResponse.role,
          status: tokenResponse.status,
          isOAuthLogin: tokenResponse.isOAuthLogin,
          isNewUser: tokenResponse.isNewUser,
        })

        setIsLoading(false)

        // Show message if first-time user
        if (tokenResponse.isNewUser) {
          console.info('New user created via Google OAuth, awaiting admin approval')
        }

        return tokenResponse
      } catch (err) {
        const errorMessage =
          err instanceof Error ? err.message : 'Failed to exchange authorization code'
        setError(errorMessage)
        setIsLoading(false)
        throw err
      }
    },
    [authStore]
  )

  /**
   * Link Google OAuth account to existing pharmacy user.
   * Requires user's existing credentials for verification.
   *
   * @param email existing pharmacy account email
   * @param password existing pharmacy account password
   */
  const linkGoogleAccount = useCallback(
    async (email: string, password: string) => {
      try {
        setError(null)
        setIsLoading(true)

        if (!isInitialized) {
          throw new Error('Google OAuth service not initialized')
        }

        // Get authorization code from URL
        const params = new URLSearchParams(window.location.search)
        const code = params.get('code')

        if (!code) {
          throw new Error('Authorization code not found. Please complete Google sign-in.')
        }

        // Link the accounts
        const tokenResponse = await googleOAuth2Service.linkGoogleAccount(code, email, password)

        // Update authentication
        authStore.login(tokenResponse.accessToken, {
          id: tokenResponse.userId,
          email: tokenResponse.email,
          firstname: tokenResponse.firstname,
          lastname: tokenResponse.lastname,
          role: tokenResponse.role as 'ADMIN' | 'PHARMACIST' | 'WAREHOUSE_MANAGER' | 'CUSTOMER',
        })

        setUser({
          userId: tokenResponse.userId,
          email: tokenResponse.email,
          firstname: tokenResponse.firstname,
          lastname: tokenResponse.lastname,
          role: tokenResponse.role,
          status: tokenResponse.status,
          isOAuthLogin: tokenResponse.isOAuthLogin,
          isNewUser: false,
        })

        setIsLoading(false)
        return tokenResponse
      } catch (err) {
        const errorMessage = err instanceof Error ? err.message : 'Failed to link Google account'
        setError(errorMessage)
        setIsLoading(false)
        throw err
      }
    },
    [isInitialized, authStore]
  )

  /**
   * Logout and clear authentication.
   */
  const logout = useCallback(() => {
    try {
      googleOAuth2Service.clearSession()
      authStore.logout()
      setUser(null)
      setError(null)
      navigate('/login')
    } catch (err) {
      console.error('Logout error:', err)
      // Force logout anyway
      authStore.logout()
      navigate('/login')
    }
  }, [authStore, navigate])

  /**
   * Clear error message.
   */
  const clearError = useCallback(() => {
    setError(null)
  }, [])

  return {
    isLoading,
    user,
    error,
    isInitialized,
    loginWithGoogle,
    linkGoogleAccount,
    logout,
    clearError,
  }
}

/**
 * Export a hook for handling OAuth callback.
 * Use this in your callback page component.
 *
 * @param onSuccess callback when authorization is successful
 * @param onError callback when authorization fails
 */
export function useGoogleAuthCallback(
  onSuccess?: (code: string) => Promise<void>,
  onError?: (error: Error) => void
) {
  const [isProcessing, setIsProcessing] = useState(false)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    const processCallback = async () => {
      try {
        setIsProcessing(true)

        const params = new URLSearchParams(window.location.search)
        const { code } = googleOAuth2Service.extractCodeFromCallback(params)

        if (onSuccess) {
          await onSuccess(code)
        }
      } catch (err) {
        const errorMessage = err instanceof Error ? err.message : 'OAuth callback processing failed'
        setError(errorMessage)

        if (onError) {
          onError(err instanceof Error ? err : new Error(errorMessage))
        }
      } finally {
        setIsProcessing(false)
      }
    }

    if (googleOAuth2Service.isOAuthCallback()) {
      processCallback()
    }
  }, [onSuccess, onError])

  return { isProcessing, error }
}
