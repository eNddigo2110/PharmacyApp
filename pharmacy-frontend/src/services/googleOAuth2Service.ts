/**
 * Google OAuth2 Service
 * Handles OAuth2 authentication flow with Google and pharmacy backend.
 */

import apiClient from './api'
import {
  GOOGLE_CLIENT_ID,
  GOOGLE_REDIRECT_URI,
  PHARMACY_OAUTH2_EXCHANGE_ENDPOINT,
  PHARMACY_OAUTH2_USER_ENDPOINT,
  PHARMACY_OAUTH2_LINK_ENDPOINT,
  buildAuthorizationUrl,
  generateCodeVerifier,
  generateCodeChallenge,
  validateConfig,
} from '../utils/googleOAuth2Config'

export interface GoogleOAuth2Tokens {
  accessToken: string
  refreshToken?: string
  expiresIn: number
  tokenType: string
}

export interface GoogleOAuth2User {
  userId: number
  email: string
  firstname: string
  lastname: string
  role: string
  status: string
  isOAuthLogin: boolean
  isNewUser?: boolean
}

export interface GoogleTokenResponse {
  accessToken: string
  refreshToken: string
  expiresIn: number
  tokenType: string
  userId: number
  email: string
  firstname: string
  lastname: string
  role: string
  status: string
  isOAuthLogin: boolean
  isNewUser: boolean
}

/**
 * Service for Google OAuth2 authentication.
 * Implements authorization code flow with PKCE for enhanced security.
 */
class GoogleOAuth2Service {
  private codeVerifier: string | null = null
  private state: string | null = null

  /**
   * Initialize Google OAuth2 client and validate configuration.
   * Call this once at application startup.
   *
   * @throws Error if configuration is invalid
   */
  initialize(): void {
    try {
      validateConfig()
      console.log('Google OAuth2 Service initialized successfully')
    } catch (error) {
      console.error('Failed to initialize Google OAuth2:', error)
      throw error
    }
  }

  /**
   * Request authorization code from Google.
   * Redirects user to Google consent screen.
   * Uses PKCE flow for additional security.
   *
   * @param usePKCE whether to use PKCE flow (recommended for SPAs)
   */
  async requestAuthorizationCode(usePKCE: boolean = true): Promise<void> {
    try {
      // Generate PKCE parameters
      if (usePKCE) {
        this.codeVerifier = generateCodeVerifier()
        sessionStorage.setItem('oauth_code_verifier', this.codeVerifier)
      }

      // Generate state for CSRF protection
      this.state = this.generateState()
      sessionStorage.setItem('oauth_state', this.state)

      // Build authorization URL with PKCE if enabled
      let authUrl: string
      if (usePKCE) {
        const codeChallenge = await generateCodeChallenge(this.codeVerifier!)
        authUrl = buildAuthorizationUrl({
          codeChallenge,
          state: this.state,
        })
      } else {
        authUrl = buildAuthorizationUrl({
          state: this.state,
        })
      }

      // Redirect to Google authorization endpoint
      window.location.href = authUrl
    } catch (error) {
      console.error('Failed to request authorization code:', error)
      throw error
    }
  }

  /**
   * Exchange authorization code for JWT tokens.
   * Called by OAuth callback handler after user grants consent.
   *
   * @param code authorization code from Google
   * @returns tokens and user information
   * @throws Error if token exchange fails
   */
  async exchangeCodeForToken(code: string): Promise<GoogleTokenResponse> {
    try {
      if (!code) {
        throw new Error('Authorization code is required')
      }

      const codeVerifier = sessionStorage.getItem('oauth_code_verifier')

      const payload: Record<string, string> = {
        code,
        redirectUri: GOOGLE_REDIRECT_URI,
      }

      if (codeVerifier) {
        payload.codeVerifier = codeVerifier
      }

      const response = await apiClient.post<{ success: boolean; data: GoogleTokenResponse }>(
        PHARMACY_OAUTH2_EXCHANGE_ENDPOINT,
        payload
      )

      return response.data.data
    } catch (error) {
      console.error('Token exchange failed:', error)
      throw error
    } finally {
      // Clean up PKCE verifier from session
      sessionStorage.removeItem('oauth_code_verifier')
      sessionStorage.removeItem('oauth_state')
    }
  }

  /**
   * Get current OAuth2 authenticated user.
   * Requires valid JWT token in Authorization header.
   *
   * @param token JWT access token
   * @returns current user information
   */
  async getCurrentUser(token: string): Promise<GoogleOAuth2User> {
    try {
      const response = await apiClient.get<{ success: boolean; data: GoogleOAuth2User }>(
        PHARMACY_OAUTH2_USER_ENDPOINT,
        {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }
      )

      return response.data.data
    } catch (error) {
      console.error('Failed to get current user:', error)
      throw error
    }
  }

  /**
   * Link Google OAuth account to existing pharmacy user account.
   * Requires authentication with existing account password.
   *
   * @param code authorization code from Google
   * @param email existing pharmacy account email
   * @param password existing pharmacy account password
   * @returns updated tokens and user information
   */
  async linkGoogleAccount(
    code: string,
    email: string,
    password: string
  ): Promise<GoogleTokenResponse> {
    try {
      const codeVerifier = sessionStorage.getItem('oauth_code_verifier')

      const payload: Record<string, string> = {
        code,
        email,
        password,
        redirectUri: GOOGLE_REDIRECT_URI,
      }

      if (codeVerifier) {
        payload.codeVerifier = codeVerifier
      }

      const response = await apiClient.post<{ success: boolean; data: GoogleTokenResponse }>(
        PHARMACY_OAUTH2_LINK_ENDPOINT,
        payload
      )

      return response.data.data
    } catch (error) {
      console.error('Failed to link Google account:', error)
      throw error
    } finally {
      sessionStorage.removeItem('oauth_code_verifier')
    }
  }

  /**
   * Extract authorization code and state from URL parameters.
   * Called by OAuth callback handler.
   *
   * @param searchParams URL search parameters
   * @returns code and state if successful
   * @throws Error if parameters are missing or invalid
   */
  extractCodeFromCallback(searchParams: URLSearchParams): { code: string; state?: string } {
    const code = searchParams.get('code')
    const state = searchParams.get('state')
    const error = searchParams.get('error')
    const errorDescription = searchParams.get('error_description')

    if (error) {
      throw new Error(`OAuth2 error: ${error} - ${errorDescription || 'Unknown error'}`)
    }

    if (!code) {
      throw new Error('Authorization code not found in callback URL')
    }

    // Verify state matches to prevent CSRF attacks
    const savedState = sessionStorage.getItem('oauth_state')
    if (state && savedState && state !== savedState) {
      throw new Error('State mismatch - possible CSRF attack')
    }

    return { code, state: state || undefined }
  }

  /**
   * Clear OAuth2 session data.
   * Call this on logout to clean up stored OAuth parameters.
   */
  clearSession(): void {
    sessionStorage.removeItem('oauth_code_verifier')
    sessionStorage.removeItem('oauth_state')
    this.codeVerifier = null
    this.state = null
  }

  /**
   * Generate random state string for CSRF protection.
   *
   * @returns random state string
   */
  private generateState(): string {
    const randomString = Math.random().toString(36).substring(2, 15)
    return randomString + Math.random().toString(36).substring(2, 15)
  }

  /**
   * Check if authorization code is present in current URL.
   *
   * @returns true if callback from OAuth provider
   */
  isOAuthCallback(): boolean {
    const params = new URLSearchParams(window.location.search)
    return params.has('code')
  }
}

export default new GoogleOAuth2Service()
