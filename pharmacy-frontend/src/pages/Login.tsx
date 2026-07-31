import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { useAuthStore } from '../stores/authStore'
import authService from '../services/authService'
import GoogleSignInButton from '../components/GoogleSignInButton'
import { useGoogleAuth } from '../hooks/useGoogleAuth'

export default function Login() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [isRegister, setIsRegister] = useState(false)
  const [firstname, setFirstname] = useState('')
  const [lastname, setLastname] = useState('')
  
  const navigate = useNavigate()
  const { login } = useAuthStore()
  const { loginWithGoogle, isLoading: isGoogleLoading, error: googleError, clearError: clearGoogleError } = useGoogleAuth()

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault()
    setError('')
    setLoading(true)

    try {
      console.log('Attempting login with:', { email, password: '***' })
      const response = await authService.login({ email, password })
      console.log('Login response:', response)
      
      login(response.accessToken, {
        id: response.userId,
        email: response.email,
        firstname: response.firstname,
        lastname: response.lastname,
        role: response.role as 'ADMIN' | 'PHARMACIST' | 'WAREHOUSE_MANAGER' | 'CUSTOMER',
      })
      console.log('Auth state updated, navigating to home')
      navigate('/')
    } catch (err: any) {
      console.error('Login error:', err)
      const errorMsg = err?.response?.data?.message || err?.message || 'Login failed. Please try again.'
      setError(errorMsg)
      setLoading(false)
    }
  }

  const handleRegister = async (e: React.FormEvent) => {
    e.preventDefault()
    setError('')
    setLoading(true)

    try {
      const response = await authService.register({
        email,
        firstname,
        lastname,
        password,
      })
      
      // Show success message - user must wait for admin approval
      setError('')
      setIsRegister(false)
      
      // Show pending approval message
      alert(
        'Registration successful! Please wait for admin approval.\n\n' +
        'An administrator will review your registration and notify you once approved.'
      )
      
      // Reset form
      setEmail('')
      setPassword('')
      setFirstname('')
      setLastname('')
      
    } catch (err: any) {
      console.error('Registration error:', err)
      setError(err.response?.data?.message || 'Registration failed. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  const handleSubmit = (e: React.FormEvent) => {
    if (isRegister) {
      handleRegister(e)
    } else {
      handleLogin(e)
    }
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-600 to-blue-800 flex items-center justify-center px-4">
      <div className="bg-white rounded-lg shadow-xl p-8 w-full max-w-md">
        <h1 className="text-3xl font-bold text-center text-gray-900 mb-2">Pharmacy System</h1>
        <p className="text-center text-gray-600 mb-8">Management Platform</p>

        {(error || googleError) && (
          <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4 flex justify-between items-start">
            <span>{error || googleError}</span>
            {googleError && (
              <button
                onClick={clearGoogleError}
                className="text-red-700 hover:text-red-900"
              >
                ✕
              </button>
            )}
          </div>
        )}

        {/* Google Sign-In Button */}
        <GoogleSignInButton
          onClick={loginWithGoogle}
          isLoading={isGoogleLoading}
          isDisabled={loading}
          text={isRegister ? 'Sign up with Google' : 'Sign in with Google'}
          variant="primary"
          fullWidth
          className="mb-4"
        />

        <div className="relative mb-4">
          <div className="absolute inset-0 flex items-center">
            <div className="w-full border-t border-gray-300" />
          </div>
          <div className="relative flex justify-center text-sm">
            <span className="px-2 bg-white text-gray-500">OR</span>
          </div>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4">
          {isRegister && (
            <>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  First Name
                </label>
                <input
                  type="text"
                  value={firstname}
                  onChange={(e) => setFirstname(e.target.value)}
                  placeholder="Enter your first name"
                  className="input"
                  required={isRegister}
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Last Name
                </label>
                <input
                  type="text"
                  value={lastname}
                  onChange={(e) => setLastname(e.target.value)}
                  placeholder="Enter your last name"
                  className="input"
                  required={isRegister}
                />
              </div>
            </>
          )}

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Email
            </label>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="Enter your email"
              className="input"
              required
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Password
            </label>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Enter your password"
              className="input"
              required
            />
          </div>

          {!isRegister && (
            <div className="text-right">
              <Link
                to="/forgot-password"
                className="text-blue-600 hover:text-blue-700 text-sm font-medium"
              >
                Forgot password?
              </Link>
            </div>
          )}

          <button
            type="submit"
            disabled={loading}
            className="w-full btn-primary disabled:opacity-50 disabled:cursor-not-allowed"
          >
            {loading ? 'Loading...' : isRegister ? 'Register' : 'Login'}
          </button>
        </form>

        <div className="mt-6 pt-6 border-t border-gray-200 text-center">
          <button
            type="button"
            onClick={() => {
              setIsRegister(!isRegister)
              setError('')
            }}
            className="text-blue-600 hover:text-blue-700 text-sm font-medium"
          >
            {isRegister ? 'Already have an account? Login' : "Don't have an account? Register"}
          </button>
        </div>
      </div>
    </div>
  )
}
