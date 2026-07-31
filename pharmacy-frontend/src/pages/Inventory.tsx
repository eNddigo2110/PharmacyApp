import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import inventoryService from '../services/inventoryService'
import { useAuthStore } from '../stores/authStore'

interface InventoryItem {
  id: number
  pharmacyName?: string
  pharmacyId: number
  drugName?: string
  drugId: number
  quantity: number
  minThreshold: number
  maxThreshold: number
  lastUpdated: string
  createdAt: string
}

export default function Inventory() {
  const navigate = useNavigate()
  const { isAuthenticated } = useAuthStore()
  const [items, setItems] = useState<InventoryItem[]>([])
  const [lowStock, setLowStock] = useState<InventoryItem[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [showLowOnly, setShowLowOnly] = useState(false)

  useEffect(() => {
    if (!isAuthenticated) {
      navigate('/login')
      return
    }

    const fetchInventory = async () => {
      try {
        const allItems = await inventoryService.getAllInventory()
        setItems(allItems || [])
        
        // Filter low stock items (quantity < minThreshold)
        const lowStockItems = allItems.filter(item => item.quantity < item.minThreshold)
        setLowStock(lowStockItems)
        setError(null)
      } catch (err) {
        console.error('Failed to fetch inventory:', err)
        setError('Failed to load inventory')
      } finally {
        setLoading(false)
      }
    }

    fetchInventory()
  }, [isAuthenticated, navigate])

  const displayItems = showLowOnly ? lowStock : items

  if (loading) {
    return <div className="max-w-7xl mx-auto px-4 py-8">Loading...</div>
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="flex justify-between items-center mb-6">
        <h2 className="text-3xl font-bold text-gray-900">Inventory Management</h2>
        <button
          onClick={() => navigate('/inventory/add')}
          className="bg-blue-600 hover:bg-blue-700 text-white px-6 py-2 rounded transition-colors"
        >
          + Add Item
        </button>
      </div>

      <div className="mb-4 flex items-center gap-4">
        <label className="flex items-center gap-2">
          <input
            type="checkbox"
            checked={showLowOnly}
            onChange={(e) => setShowLowOnly(e.target.checked)}
            className="w-4 h-4"
          />
          <span className="text-sm text-gray-600">Show Low Stock Only ({lowStock.length})</span>
        </label>
      </div>

      {error && (
        <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
          {error}
        </div>
      )}

      {displayItems.length === 0 ? (
        <div className="bg-gray-50 border border-gray-200 rounded px-4 py-8 text-center">
          <p className="text-gray-600">
            {showLowOnly
              ? 'No low stock items found.'
              : 'No inventory items found. Click "Add Item" to get started.'}
          </p>
        </div>
      ) : (
        <div className="overflow-x-auto">
          <table className="w-full bg-white rounded-lg shadow">
            <thead className="bg-gray-100 border-b">
              <tr>
                <th className="px-6 py-3 text-left text-sm font-medium text-gray-900">Drug</th>
                <th className="px-6 py-3 text-left text-sm font-medium text-gray-900">Pharmacy</th>
                <th className="px-6 py-3 text-left text-sm font-medium text-gray-900">Quantity</th>
                <th className="px-6 py-3 text-left text-sm font-medium text-gray-900">Min Threshold</th>
                <th className="px-6 py-3 text-left text-sm font-medium text-gray-900">Status</th>
                <th className="px-6 py-3 text-left text-sm font-medium text-gray-900">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {displayItems.map((item) => {
                const isLow = item.quantity < item.minThreshold
                return (
                  <tr key={item.id} className={isLow ? 'bg-red-50 hover:bg-red-100' : 'hover:bg-gray-50'}>
                    <td className="px-6 py-4 text-sm text-gray-900">{item.drugName || 'Unknown'}</td>
                    <td className="px-6 py-4 text-sm text-gray-600">{item.pharmacyName || 'Unknown'}</td>
                    <td className="px-6 py-4 text-sm text-gray-900 font-medium">{item.quantity}</td>
                    <td className="px-6 py-4 text-sm text-gray-600">{item.minThreshold}</td>
                    <td className="px-6 py-4 text-sm">
                      <span
                        className={`px-3 py-1 rounded-full text-xs font-medium ${
                          isLow
                            ? 'bg-red-200 text-red-800'
                            : 'bg-green-200 text-green-800'
                        }`}
                      >
                        {isLow ? 'Low Stock' : 'In Stock'}
                      </span>
                    </td>
                    <td className="px-6 py-4 text-sm">
                      <button
                        onClick={() => navigate(`/inventory/${item.id}`)}
                        className="text-blue-600 hover:text-blue-900 mr-3"
                      >
                        Edit
                      </button>
                      <button className="text-red-600 hover:text-red-900">Delete</button>
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
