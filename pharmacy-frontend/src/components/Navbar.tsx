import { useAuthStore } from '../stores/authStore'
import { useNavigate, useLocation } from 'react-router-dom'

export default function Navbar() {
  const { logout, user } = useAuthStore()
  const navigate = useNavigate()
  const location = useLocation()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  const isActive = (path: string) => location.pathname === path
  const isAdmin = user?.role === 'ADMIN'
  const isCustomer = user?.role === 'CUSTOMER'

  return (
    <nav className="bg-blue-600 text-white shadow-lg">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between items-center h-16">
          <div className="flex items-center gap-8">
            <button
              onClick={() => navigate('/')}
              className="text-2xl font-bold hover:text-blue-100 transition-colors"
            >
              Pharmacy Management
            </button>
            <div className="hidden md:flex gap-4">
              <button
                onClick={() => navigate('/')}
                className={`px-3 py-2 rounded transition-colors ${
                  isActive('/') ? 'bg-blue-700' : 'hover:bg-blue-700'
                }`}
              >
                Dashboard
              </button>

              {/* Admin Navigation */}
              {isAdmin && (
                <>
                  <button
                    onClick={() => navigate('/drugs')}
                    className={`px-3 py-2 rounded transition-colors ${
                      isActive('/drugs') ? 'bg-blue-700' : 'hover:bg-blue-700'
                    }`}
                  >
                    Drugs
                  </button>
                  <button
                    onClick={() => navigate('/drugs/search')}
                    className={`px-3 py-2 rounded transition-colors ${
                      isActive('/drugs/search') ? 'bg-blue-700' : 'hover:bg-blue-700'
                    }`}
                  >
                    Search
                  </button>
                  <button
                    onClick={() => navigate('/inventory')}
                    className={`px-3 py-2 rounded transition-colors ${
                      isActive('/inventory') ? 'bg-blue-700' : 'hover:bg-blue-700'
                    }`}
                  >
                    Inventory
                  </button>
                  <button
                    onClick={() => navigate('/inventory/dashboard')}
                    className={`px-3 py-2 rounded transition-colors ${
                      isActive('/inventory/dashboard') ? 'bg-blue-700' : 'hover:bg-blue-700'
                    }`}
                  >
                    Dashboard
                  </button>
                  <button
                    onClick={() => navigate('/inventory/management')}
                    className={`px-3 py-2 rounded transition-colors ${
                      isActive('/inventory/management') ? 'bg-blue-700' : 'hover:bg-blue-700'
                    }`}
                  >
                    Management
                  </button>
                  <button
                    onClick={() => navigate('/reports')}
                    className={`px-3 py-2 rounded transition-colors ${
                      isActive('/reports') ? 'bg-blue-700' : 'hover:bg-blue-700'
                    }`}
                  >
                    Reports
                  </button>
                  <button
                    onClick={() => navigate('/admin/approvals')}
                    className={`px-3 py-2 rounded transition-colors ${
                      isActive('/admin/approvals') ? 'bg-blue-700' : 'hover:bg-blue-700'
                    }`}
                  >
                    Approvals
                  </button>
                </>
              )}

              {/* Customer Navigation */}
              {isCustomer && (
                <>
                  <button
                    onClick={() => navigate('/catalog')}
                    className={`px-3 py-2 rounded transition-colors ${
                      isActive('/catalog') ? 'bg-blue-700' : 'hover:bg-blue-700'
                    }`}
                  >
                    Catalog
                  </button>
                </>
              )}

              {/* Shared Navigation */}
              <button
                onClick={() => navigate('/orders')}
                className={`px-3 py-2 rounded transition-colors ${
                  isActive('/orders') ? 'bg-blue-700' : 'hover:bg-blue-700'
                }`}
              >
                Orders
              </button>
            </div>
          </div>
          <div className="flex items-center gap-4">
            <div className="text-sm">
              <span className="font-medium">{user?.firstname} {user?.lastname}</span>
              <span className="text-blue-200 ml-2">({user?.role})</span>
            </div>
            <button
              onClick={handleLogout}
              className="bg-red-600 hover:bg-red-700 px-4 py-2 rounded transition-colors"
            >
              Logout
            </button>
          </div>
        </div>
      </div>
    </nav>
  )
}
