import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import inventoryService from '../services/inventoryService'
import { useAuthStore } from '../stores/authStore'

export default function AddInventory() {
  const navigate = useNavigate()
  const { isAuthenticated } = useAuthStore()
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [formData, setFormData] = useState({
    pharmacyId: '1',
    drugId: '1',
    quantity: '',
    minThreshold: '',
    maxThreshold: '',
  })

  if (!isAuthenticated) {
    navigate('/login')
    return null
  }

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
    const { name, value } = e.target
    setFormData(prev => ({ ...prev, [name]: value }))
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setLoading(true)
    setError(null)

    try {
      await inventoryService.createInventory({
        pharmacyId: parseInt(formData.pharmacyId),
        drugId: parseInt(formData.drugId),
        quantity: parseInt(formData.quantity),
        minThreshold: parseInt(formData.minThreshold),
        maxThreshold: parseInt(formData.maxThreshold),
      })
      navigate('/inventory')
    } catch (err: any) {
      console.error('Failed to create inventory item:', err)
      let errorMessage = 'Failed to create inventory item'
      
      // Try to extract error message from response
      if (err.response?.data?.message) {
        errorMessage = err.response.data.message
      } else if (err.response?.data?.error) {
        errorMessage = err.response.data.error
      } else if (err.message) {
        errorMessage = err.message
      }
      
      // Check for common constraint violations
      if (errorMessage.includes('unique constraint') || errorMessage.includes('Unique index')) {
        errorMessage = 'This pharmacy-drug combination already exists. Please choose a different combination.'
      }
      
      setError(errorMessage)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="max-w-2xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <h2 className="text-3xl font-bold text-gray-900 mb-6">Add Inventory Item</h2>

      {error && (
        <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
          {error}
        </div>
      )}

      <form onSubmit={handleSubmit} className="bg-white rounded-lg shadow p-6 space-y-6">
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">Pharmacy *</label>
            <select
              name="pharmacyId"
              value={formData.pharmacyId}
              onChange={handleChange}
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            >
              <option value="1">Central Pharmacy (New York)</option>
              <option value="2">Downtown Pharmacy (Boston)</option>
              <option value="3">Community Health (Chicago)</option>
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">Drug *</label>
            <select
              name="drugId"
              value={formData.drugId}
              onChange={handleChange}
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            >
              <option value="1">Amoxicillin 500mg</option>
              <option value="2">Ibuprofen 400mg</option>
              <option value="3">Aspirin 100mg</option>
              <option value="4">Vitamin C 1000mg</option>
              <option value="5">Vitamin B Complex</option>
              <option value="6">Lisinopril 10mg</option>
            </select>
          </div>
        </div>

        <div className="bg-blue-50 border border-blue-200 rounded p-4 text-sm text-blue-800">
          <p><strong>Note:</strong> Each pharmacy can only have one inventory entry per drug. If you see an error "already exists", try a different pharmacy/drug combination.</p>
        </div>

        <div className="grid grid-cols-3 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">Quantity *</label>
            <input
              type="number"
              name="quantity"
              value={formData.quantity}
              onChange={handleChange}
              required
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              placeholder="0"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">Min Threshold *</label>
            <input
              type="number"
              name="minThreshold"
              value={formData.minThreshold}
              onChange={handleChange}
              required
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              placeholder="0"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">Max Threshold *</label>
            <input
              type="number"
              name="maxThreshold"
              value={formData.maxThreshold}
              onChange={handleChange}
              required
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              placeholder="0"
            />
          </div>
        </div>

        <div className="flex gap-4">
          <button
            type="submit"
            disabled={loading}
            className="flex-1 bg-blue-600 hover:bg-blue-700 disabled:bg-gray-400 text-white px-6 py-2 rounded transition-colors"
          >
            {loading ? 'Adding...' : 'Add Item'}
          </button>
          <button
            type="button"
            onClick={() => navigate('/inventory')}
            className="flex-1 bg-gray-300 hover:bg-gray-400 text-gray-900 px-6 py-2 rounded transition-colors"
          >
            Cancel
          </button>
        </div>
      </form>
    </div>
  )
}
