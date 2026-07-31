import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import orderService, { OrderDTO } from '../services/orderService'
import { useAuthStore } from '../stores/authStore'

// Helper function to format price
const formatPrice = (price: any): string => {
  if (!price && price !== 0) return '$0.00'
  const numPrice = typeof price === 'string' ? parseFloat(price) : price
  return isNaN(numPrice) ? '$0.00' : `$${numPrice.toFixed(2)}`
}

export default function OrderDetails() {
  const navigate = useNavigate()
  const { id } = useParams<{ id: string }>()
  const { isAuthenticated } = useAuthStore()
  const [order, setOrder] = useState<OrderDTO | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    if (!isAuthenticated) {
      navigate('/login')
      return
    }

    if (!id) {
      setError('Order ID not provided')
      setLoading(false)
      return
    }

    const fetchOrder = async () => {
      try {
        setLoading(true)
        const orderData = await orderService.getOrderById(parseInt(id))
        setOrder(orderData)
        setError(null)
      } catch (err) {
        console.error('Failed to fetch order:', err)
        setError('Failed to load order details')
      } finally {
        setLoading(false)
      }
    }

    fetchOrder()
  }, [id, isAuthenticated, navigate])

  const statusColors: Record<string, string> = {
    PENDING: 'bg-yellow-100 text-yellow-800',
    CONFIRMED: 'bg-blue-100 text-blue-800',
    SHIPPED: 'bg-purple-100 text-purple-800',
    DELIVERED: 'bg-green-100 text-green-800',
    CANCELLED: 'bg-red-100 text-red-800',
  }

  if (loading) {
    return (
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="text-center py-8">Loading order details...</div>
      </div>
    )
  }

  if (error || !order) {
    return (
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="bg-red-50 border border-red-200 rounded-lg p-6">
          <h2 className="text-2xl font-bold text-red-900 mb-2">Error</h2>
          <p className="text-red-700 mb-4">{error || 'Order not found'}</p>
          <button
            onClick={() => navigate('/orders')}
            className="bg-red-600 hover:bg-red-700 text-white px-6 py-2 rounded transition-colors"
          >
            Back to Orders
          </button>
        </div>
      </div>
    )
  }

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      {/* Header */}
      <div className="flex justify-between items-center mb-8">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Order #{order.id}</h1>
          <p className="text-gray-600 mt-1">
            {new Date(order.orderDate).toLocaleDateString('en-US', {
              year: 'numeric',
              month: 'long',
              day: 'numeric',
              hour: '2-digit',
              minute: '2-digit',
            })}
          </p>
        </div>
        <button
          onClick={() => navigate('/orders')}
          className="bg-gray-600 hover:bg-gray-700 text-white px-6 py-2 rounded transition-colors"
        >
          Back to Orders
        </button>
      </div>

      {/* Status and Info */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <div className="bg-white rounded-lg shadow p-6">
          <p className="text-sm text-gray-600 mb-2">Status</p>
          <span className={`inline-block px-4 py-2 rounded-full font-medium ${statusColors[order.status] || 'bg-gray-100 text-gray-800'}`}>
            {order.status}
          </span>
        </div>

        <div className="bg-white rounded-lg shadow p-6">
          <p className="text-sm text-gray-600 mb-2">Order Date</p>
          <p className="text-lg font-semibold text-gray-900">
            {new Date(order.orderDate).toLocaleDateString()}
          </p>
        </div>

        <div className="bg-white rounded-lg shadow p-6">
          <p className="text-sm text-gray-600 mb-2">Total Amount</p>
          <p className="text-3xl font-bold text-blue-600">
            {formatPrice(order.totalPrice)}
          </p>
        </div>
      </div>

      {/* Order Items */}
      <div className="bg-white rounded-lg shadow p-6 mb-8">
        <h2 className="text-2xl font-bold text-gray-900 mb-6">Order Items</h2>

        {order.items && order.items.length > 0 ? (
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead className="bg-gray-100 border-b">
                <tr>
                  <th className="px-6 py-3 text-left text-sm font-medium text-gray-900">Item</th>
                  <th className="px-6 py-3 text-right text-sm font-medium text-gray-900">Quantity</th>
                  <th className="px-6 py-3 text-right text-sm font-medium text-gray-900">Unit Price</th>
                  <th className="px-6 py-3 text-right text-sm font-medium text-gray-900">Total</th>
                </tr>
              </thead>
              <tbody>
                {order.items.map((item) => (
                  <tr key={item.id} className="border-b hover:bg-gray-50">
                    <td className="px-6 py-4 text-sm">
                      <p className="font-medium text-gray-900">{item.drugName || `Drug #${item.drugId}`}</p>
                    </td>
                    <td className="px-6 py-4 text-sm text-right text-gray-600">{item.quantity}</td>
                    <td className="px-6 py-4 text-sm text-right text-gray-600">
                      {formatPrice(item.unitPrice)}
                    </td>
                    <td className="px-6 py-4 text-sm text-right font-medium text-gray-900">
                      {formatPrice(item.totalPrice)}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <p className="text-gray-600">No items in this order</p>
        )}
      </div>

      {/* Notes */}
      {order.notes && (
        <div className="bg-white rounded-lg shadow p-6 mb-8">
          <h2 className="text-lg font-bold text-gray-900 mb-4">Notes</h2>
          <p className="text-gray-700">{order.notes}</p>
        </div>
      )}

      {/* Order Summary */}
      <div className="bg-gray-50 rounded-lg p-6 mb-8">
        <div className="flex justify-between items-center">
          <div>
            <p className="text-gray-600 mb-1">Order Number: <span className="font-semibold">{order.id}</span></p>
            <p className="text-gray-600">Created: {new Date(order.createdAt).toLocaleDateString()}</p>
            {order.updatedAt && (
              <p className="text-gray-600">Last Updated: {new Date(order.updatedAt).toLocaleDateString()}</p>
            )}
          </div>
          <div className="text-right">
            <p className="text-gray-600 mb-2">Grand Total</p>
            <p className="text-4xl font-bold text-blue-600">
              {formatPrice(order.totalPrice)}
            </p>
          </div>
        </div>
      </div>

      {/* Action Buttons */}
      <div className="flex gap-4 justify-between">
        <button
          onClick={() => navigate('/orders')}
          className="flex-1 bg-gray-600 hover:bg-gray-700 text-white px-6 py-3 rounded transition-colors font-medium"
        >
          Back to Orders
        </button>
        <button
          onClick={() => navigate('/catalog')}
          className="flex-1 bg-blue-600 hover:bg-blue-700 text-white px-6 py-3 rounded transition-colors font-medium"
        >
          Continue Shopping
        </button>
      </div>
    </div>
  )
}
