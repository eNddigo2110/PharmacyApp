import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import orderService from '../services/orderService'
import { useAuthStore } from '../stores/authStore'
import AdminOrders from './AdminOrders'

// Helper function to format price
const formatPrice = (price: any): string => {
  if (!price && price !== 0) return '$0.00'
  const numPrice = typeof price === 'string' ? parseFloat(price) : price
  return isNaN(numPrice) ? '$0.00' : `$${numPrice.toFixed(2)}`
}

interface OrderItem {
  id: number
  drugId: number
  drugName: string
  quantity: number
  unitPrice: number | string
  totalPrice: number | string
}

interface Order {
  id: number
  userId: number
  userEmail?: string
  status: 'PENDING' | 'CONFIRMED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED'
  orderDate: string
  totalPrice: number | string
  notes?: string
  items: OrderItem[]
}

export default function Orders() {
  const navigate = useNavigate()
  const { isAuthenticated, user } = useAuthStore()
  const [orders, setOrders] = useState<Order[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [filterStatus, setFilterStatus] = useState<string>('ALL')

  // If user is admin, show AdminOrders component instead
  if (user?.role === 'ADMIN') {
    return <AdminOrders />
  }

  useEffect(() => {
    if (!isAuthenticated || !user) {
      navigate('/login')
      return
    }

    const fetchOrders = async () => {
      try {
        setLoading(true)
        let userOrders
        if (user.role === 'ADMIN') {
          // Admin sees all orders
          userOrders = await orderService.getAllOrders()
        } else {
          // Customer sees only their orders
          userOrders = await orderService.getUserOrders(user.id)
        }
        setOrders(userOrders)
        setError(null)
      } catch (err) {
        console.error('Failed to fetch orders:', err)
        setError('Failed to load orders')
      } finally {
        setLoading(false)
      }
    }

    fetchOrders()
  }, [isAuthenticated, user, navigate])

  const statusColors: { [key in Order['status']]: string } = {
    PENDING: 'bg-yellow-100 text-yellow-800',
    CONFIRMED: 'bg-blue-100 text-blue-800',
    SHIPPED: 'bg-purple-100 text-purple-800',
    DELIVERED: 'bg-green-100 text-green-800',
    CANCELLED: 'bg-red-100 text-red-800',
  }

  const filteredOrders = filterStatus === 'ALL' ? orders : orders.filter(o => o.status === filterStatus)
  const pendingCount = orders.filter(o => o.status === 'PENDING').length
  const deliveredCount = orders.filter(o => o.status === 'DELIVERED').length
  const cancelledCount = orders.filter(o => o.status === 'CANCELLED').length

  if (loading) {
    return <div className="max-w-7xl mx-auto px-4 py-8">Loading...</div>
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="flex justify-between items-center mb-6">
        <h2 className="text-3xl font-bold text-gray-900">Orders</h2>
        <button
          onClick={() => navigate('/orders/add')}
          className="bg-blue-600 hover:bg-blue-700 text-white px-6 py-2 rounded transition-colors"
        >
          + New Order
        </button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
        <div className="bg-yellow-50 border border-yellow-200 rounded p-4">
          <p className="text-sm text-gray-600">Pending Orders</p>
          <p className="text-3xl font-bold text-yellow-600">{pendingCount}</p>
        </div>
        <div className="bg-blue-50 border border-blue-200 rounded p-4">
          <p className="text-sm text-gray-600">Total Orders</p>
          <p className="text-3xl font-bold text-blue-600">{orders.length}</p>
        </div>
        <div className="bg-green-50 border border-green-200 rounded p-4">
          <p className="text-sm text-gray-600">Delivered</p>
          <p className="text-3xl font-bold text-green-600">{deliveredCount}</p>
        </div>
        <div className="bg-red-50 border border-red-200 rounded p-4">
          <p className="text-sm text-gray-600">Cancelled</p>
          <p className="text-3xl font-bold text-red-600">{cancelledCount}</p>
        </div>
      </div>

      {error && (
        <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
          {error}
        </div>
      )}

      <div className="mb-4">
        <label className="text-sm font-medium text-gray-700">Filter by Status:</label>
        <select
          value={filterStatus}
          onChange={(e) => setFilterStatus(e.target.value)}
          className="mt-1 px-3 py-2 border border-gray-300 rounded-md"
        >
          <option value="ALL">All Orders</option>
          <option value="PENDING">Pending</option>
          <option value="CONFIRMED">Confirmed</option>
          <option value="SHIPPED">Shipped</option>
          <option value="DELIVERED">Delivered</option>
          <option value="CANCELLED">Cancelled</option>
        </select>
      </div>

      {filteredOrders.length === 0 ? (
        <div className="bg-gray-50 border border-gray-200 rounded px-4 py-8 text-center">
          <p className="text-gray-600">
            {orders.length === 0 ? 'No orders found. Click "New Order" to create one.' : 'No orders match the selected filter.'}
          </p>
        </div>
      ) : (
        <div className="space-y-6">
          {filteredOrders.map((order) => (
            <div key={order.id} className="bg-white rounded-lg shadow p-6">
              {/* Order Header */}
              <div className="flex justify-between items-start mb-4">
                <div>
                  <h3 className="text-lg font-semibold text-gray-900">Order #{order.id}</h3>
                  {user?.role === 'ADMIN' && order.userEmail && (
                    <p className="text-sm text-gray-500">User: {order.userEmail}</p>
                  )}
                  <p className="text-sm text-gray-600">
                    {new Date(order.orderDate).toLocaleDateString('en-US', {
                      year: 'numeric',
                      month: 'long',
                      day: 'numeric',
                    })}
                  </p>
                </div>
                <div className="text-right">
                  <span className={`inline-block px-3 py-1 rounded-full text-sm font-medium ${statusColors[order.status]}`}>
                    {order.status}
                  </span>
                </div>
              </div>

              {/* Order Items */}
              <div className="mb-4 bg-gray-50 rounded p-4">
                <h4 className="font-medium text-gray-900 mb-3">Items</h4>
                <div className="space-y-2">
                  {order.items && order.items.length > 0 ? (
                    order.items.map((item) => (
                      <div key={item.id} className="flex justify-between items-center text-sm">
                        <div>
                          <p className="font-medium text-gray-900">{item.drugName || `Drug #${item.drugId}`}</p>
                          <p className="text-gray-600">Qty: {item.quantity} × {formatPrice(item.unitPrice)}</p>
                        </div>
                        <p className="font-semibold text-gray-900">{formatPrice(item.totalPrice)}</p>
                      </div>
                    ))
                  ) : (
                    <p className="text-gray-600">No items in this order</p>
                  )}
                </div>
              </div>

              {/* Order Notes */}
              {order.notes && (
                <div className="mb-4 text-sm">
                  <p className="font-medium text-gray-900">Notes:</p>
                  <p className="text-gray-600">{order.notes}</p>
                </div>
              )}

              {/* Order Total and Actions */}
              <div className="flex justify-between items-center pt-4 border-t">
                <div>
                  <p className="text-sm text-gray-600">Total Amount</p>
                  <p className="text-2xl font-bold text-blue-600">{formatPrice(order.totalPrice)}</p>
                </div>
                <button
                  onClick={() => navigate(`/orders/${order.id}`)}
                  className="bg-blue-600 hover:bg-blue-700 text-white px-6 py-2 rounded transition-colors"
                >
                  View Details
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
