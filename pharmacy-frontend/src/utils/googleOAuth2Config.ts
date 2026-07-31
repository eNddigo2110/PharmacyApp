/**
 * Google OAuth2 Configuration
 */

/**
 * Google OAuth2 Client ID from Google Cloud Console.
 * Must be set via environment variable VITE_GOOGLE_CLIENT_ID
 */
export const GOOGLE_CLIENT_ID = import.meta.env.VITE_GOOGLE_CLIENT_ID || '';

/**
 * OAuth2 redirect URI where Google will redirect after user consent.
 * Must match one of the URIs registered in Google Cloud Console.
 */
export const GOOGLE_REDIRECT_URI = import.meta.env.VITE_GOOGLE_REDIRECT_URI ||
  `${window.location.origin}/auth/callback`;

/**
 * OAuth2 authorization endpoint on Google's servers.
 */
export const GOOGLE_AUTH_ENDPOINT = 'https://accounts.google.com/o/oauth2/v2/auth';

/**
 * OAuth2 token endpoint for exchanging authorization code.
 * Typically called from backend, not frontend.
 */
export const GOOGLE_TOKEN_ENDPOINT = 'https://oauth2.googleapis.com/token';

/**
 * OAuth2 scopes requested from Google.
 * - openid: OpenID Connect identity
 * - profile: User's name and picture
 * - email: User's email address
 */
export const GOOGLE_SCOPES = ['openid', 'profile', 'email'];

/**
 * Pharmacy backend OAuth2 endpoint for code exchange.
 */
export const PHARMACY_OAUTH2_EXCHANGE_ENDPOINT = '/oauth2/google/exchange';

/**
 * Pharmacy backend endpoint to get current OAuth user.
 */
export const PHARMACY_OAUTH2_USER_ENDPOINT = '/oauth2/user';

/**
 * Pharmacy backend endpoint to link Google to existing account.
 */
export const PHARMACY_OAUTH2_LINK_ENDPOINT = '/oauth2/link-account';

/**
 * Valid response types for OAuth2 authorization request.
 * 'code' is used for authorization code flow (recommended).
 */
export const GOOGLE_RESPONSE_TYPE = 'code';

/**
 * OAuth2 prompt parameter.
 * 'consent' forces showing consent screen even if user already granted access.
 */
export const GOOGLE_PROMPT = 'consent';

/**
 * Generate PKCE code challenge from a verifier.
 * PKCE (Proof Key for Public Clients) adds extra security layer.
 *
 * @param verifier - random string (code verifier)
 * @returns base64-url encoded SHA256 hash of verifier
 */
export async function generateCodeChallenge(verifier: string): Promise<string> {
  const encoder = new TextEncoder();
  const data = encoder.encode(verifier);
  const hashBuffer = await crypto.subtle.digest('SHA-256', data);
  const hashArray = Array.from(new Uint8Array(hashBuffer));
  const hashString = String.fromCharCode.apply(null, hashArray);
  return btoa(hashString)
    .replace(/\+/g, '-')
    .replace(/\//g, '_')
    .replace(/=/g, '');
}

/**
 * Generate random PKCE code verifier.
 * Verifier is a random 43-128 character string.
 *
 * @returns random code verifier
 */
export function generateCodeVerifier(): string {
  const characters =
    'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-._~';
  let verifier = '';
  for (let i = 0; i < 128; i++) {
    verifier += characters.charAt(Math.floor(Math.random() * characters.length));
  }
  return verifier;
}

/**
 * Build Google OAuth2 authorization URL.
 *
 * @param options optional configuration
 * @returns authorization URL to redirect user to
 */
export function buildAuthorizationUrl(options?: {
  codeChallenge?: string;
  state?: string;
}): string {
  const params = new URLSearchParams({
    client_id: GOOGLE_CLIENT_ID,
    redirect_uri: GOOGLE_REDIRECT_URI,
    response_type: GOOGLE_RESPONSE_TYPE,
    scope: GOOGLE_SCOPES.join(' '),
    prompt: GOOGLE_PROMPT,
    ...(options?.codeChallenge && {
      code_challenge: options.codeChallenge,
      code_challenge_method: 'S256',
    }),
    ...(options?.state && {
      state: options.state,
    }),
  });

  return `${GOOGLE_AUTH_ENDPOINT}?${params.toString()}`;
}

/**
 * Validate that all required Google OAuth2 configuration is set.
 *
 * @returns true if configuration is valid
 * @throws Error if configuration is invalid
 */
export function validateConfig(): boolean {
  if (!GOOGLE_CLIENT_ID) {
    throw new Error('Google OAuth2 Client ID is not configured (VITE_GOOGLE_CLIENT_ID)');
  }
  if (!GOOGLE_REDIRECT_URI) {
    throw new Error('Google OAuth2 Redirect URI is not configured');
  }
  return true;
}
