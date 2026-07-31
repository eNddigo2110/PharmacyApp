import { useEffect, useState, useCallback, useRef } from 'react'
import { useNavigate } from 'react-router-dom'
import drugService from '../services/drugService'
import inventoryService from '../services/inventoryService'
import orderService from '../services/orderService'
import { useAuthStore } from '../stores/authStore'

interface Metrics {
  totalDrugs: number
  lowStockItems: number
  expiringDrugs: number
  pendingOrders: number
  loading: boolean
  error: string | null
}

export default function Home() {
  const navigate = useNavigate()
  const { isAuthenticated, token, user } = useAuthStore()
  const redirectTimeoutRef = useRef<NodeJS.Timeout | null>(null)
  const [metrics, setMetrics] = useState<Metrics>({
    totalDrugs: 0,
    lowStockItems: 0,
    expiringDrugs: 0,
    pendingOrders: 0,
    loading: true,
    error: null,
  })

  // Redirect to login if not authenticated (with debounce to prevent circular redirects)
  useEffect(() => {
    if (isAuthenticated && token) {
      // Clear any pending redirects if we're now authenticated
      if (redirectTimeoutRef.current) {
        clearTimeout(redirectTimeoutRef.current)
        redirectTimeoutRef.current = null
      }
      return
    }

    // Only redirect after a short delay to allow auth state to update
    redirectTimeoutRef.current = setTimeout(() => {
      if (!isAuthenticated || !token) {
        navigate('/login', { replace: true })
      }
    }, 100)

    return () => {
      if (redirectTimeoutRef.current) {
        clearTimeout(redirectTimeoutRef.current)
      }
    }
  }, [isAuthenticated, token, navigate])

  // Fetch metrics only after authentication is confirmed
  const fetchMetrics = useCallback(async () => {
    if (!isAuthenticated || !token) {
      return
    }

    try {
      setMetrics((prev) => ({ ...prev, loading: true, error: null }))
      // Fetch all metrics in parallel
      const [drugs, lowStock, expiring, pendingCount] = await Promise.all([
        drugService.getAllDrugs(0, 1).then((data) => data.totalElements).catch(() => 0),
        inventoryService.getLowStockItems().then((data) => data.length).catch(() => 0),
        drugService.getExpiringDrugs(30).then((data) => data.length).catch(() => 0),
        orderService.getPendingOrdersCount().catch(() => 0),
      ])

      setMetrics({
        totalDrugs: drugs,
        lowStockItems: lowStock,
        expiringDrugs: expiring,
        pendingOrders: pendingCount,
        loading: false,
        error: null,
      })
    } catch (err) {
      console.error('Failed to fetch metrics:', err)
      setMetrics((prev) => ({
        ...prev,
        loading: false,
        error: 'Failed to load dashboard metrics',
      }))
    }
  }, [isAuthenticated, token])

  useEffect(() => {
    fetchMetrics()
  }, [fetchMetrics])

  // Customer Dashboard
  if (user?.role === 'CUSTOMER') {
    return (
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <div className="mb-8">
          <h2 className="text-3xl font-bold text-gray-900">Welcome, {user.firstname}!</h2>
          <p className="text-gray-600 mt-2">Find and order medicines from nearby pharmacies</p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          <button
            onClick={() => navigate('/catalog')}
            className="bg-gradient-to-br from-blue-500 to-blue-600 text-white rounded-lg shadow-lg p-8 hover:shadow-xl hover:scale-105 transition-all cursor-pointer"
          >
            <div className="text-4xl mb-4">🔍</div>
            <h3 className="text-2xl font-bold mb-2">Browse Catalog</h3>
            <p className="text-blue-100">Search for medicines and check availability in pharmacies near you</p>
          </button>

          <button
            onClick={() => navigate('/orders')}
            className="bg-gradient-to-br from-green-500 to-green-600 text-white rounded-lg shadow-lg p-8 hover:shadow-xl hover:scale-105 transition-all cursor-pointer"
          >
            <div className="text-4xl mb-4">📦</div>
            <h3 className="text-2xl font-bold mb-2">My Orders</h3>
            <p className="text-green-100">View and track your medicine orders</p>
          </button>
        </div>

        <div className="mt-12 bg-blue-50 border border-blue-200 rounded-lg p-6">
          <h3 className="text-lg font-semibold text-blue-900 mb-2">How to Order</h3>
          <ol className="list-decimal list-inside space-y-2 text-blue-800">
            <li>Go to <strong>Browse Catalog</strong></li>
            <li>Search for the medicine you need</li>
            <li>Filter by city or pharmacy</li>
            <li>Click <strong>Order Now</strong> on your preferred pharmacy</li>
            <li>Complete your order and wait for confirmation</li>
          </ol>
        </div>
      </div>
    )
  }

  // Admin Dashboard
  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <div className="mb-8">
        <h2 className="text-3xl font-bold text-gray-900">Admin Dashboard</h2>
        <p className="text-gray-600 mt-2">Manage drugs, inventory, and user approvals</p>
      </div>

      {metrics.error && (
        <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
          {metrics.error}
        </div>
      )}
      
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        <button
          onClick={() => navigate('/drugs')}
          className="card cursor-pointer hover:shadow-lg hover:scale-105 transition-all"
        >
          <h3 className="text-lg font-semibold text-gray-800">Total Drugs</h3>
          <p className="text-3xl font-bold text-blue-600 mt-2">
            {metrics.loading ? '...' : metrics.totalDrugs}
          </p>
          <p className="text-sm text-gray-500 mt-3">Click to view all drugs</p>
        </button>
        
        <button
          onClick={() => navigate('/inventory')}
          className="card cursor-pointer hover:shadow-lg hover:scale-105 transition-all"
        >
          <h3 className="text-lg font-semibold text-gray-800">Low Stock Items</h3>
          <p className="text-3xl font-bold text-amber-600 mt-2">
            {metrics.loading ? '...' : metrics.lowStockItems}
          </p>
          <p className="text-sm text-gray-500 mt-3">Click to manage inventory</p>
        </button>
        
        <button
          onClick={() => navigate('/admin/approvals')}
          className="card cursor-pointer hover:shadow-lg hover:scale-105 transition-all"
        >
          <h3 className="text-lg font-semibold text-gray-800">Pending Approvals</h3>
          <p className="text-3xl font-bold text-purple-600 mt-2">
            {metrics.loading ? '...' : '?'}
          </p>
          <p className="text-sm text-gray-500 mt-3">Approve new users</p>
        </button>
        
        <button
          onClick={() => navigate('/orders')}
          className="card cursor-pointer hover:shadow-lg hover:scale-105 transition-all"
        >
          <h3 className="text-lg font-semibold text-gray-800">Pending Orders</h3>
          <p className="text-3xl font-bold text-green-600 mt-2">
            {metrics.loading ? '...' : metrics.pendingOrders}
          </p>
          <p className="text-sm text-gray-500 mt-3">Click to view orders</p>
        </button>
      </div>

      <div className="bg-blue-50 border border-blue-200 rounded-lg p-6">
        <h3 className="text-lg font-semibold text-blue-900 mb-4">Quick Actions</h3>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <button
            onClick={() => navigate('/drugs/add')}
            className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 font-medium"
          >
            + Add New Drug
          </button>
          <button
            onClick={() => navigate('/inventory/add')}
            className="px-4 py-2 bg-green-600 text-white rounded hover:bg-green-700 font-medium"
          >
            + Add Inventory
          </button>
          <button
            onClick={() => navigate('/admin/approvals')}
            className="px-4 py-2 bg-purple-600 text-white rounded hover:bg-purple-700 font-medium"
          >
            Review Approvals
          </button>
        </div>
      </div>
    </div>
  )
}
