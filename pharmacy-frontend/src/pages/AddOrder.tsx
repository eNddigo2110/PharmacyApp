import { useState, useEffect } from 'react'
import { useNavigate, useLocation } from 'react-router-dom'
import orderService from '../services/orderService'
import { useAuthStore } from '../stores/authStore'

interface SelectedDrug {
  id: number
  name: string
  price: number
  description: string
  availableQuantity?: number // Max available from pharmacy
}

interface SelectedPharmacy {
  id: number
  name: string
  city: string
  phone?: string
}

export default function AddOrder() {
  const navigate = useNavigate()
  const location = useLocation()
  const { isAuthenticated, user } = useAuthStore()
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [selectedDrug, setSelectedDrug] = useState<SelectedDrug | null>(null)
  const [selectedPharmacy, setSelectedPharmacy] = useState<SelectedPharmacy | null>(null)
  const [items, setItems] = useState<Array<{ drugId: number; quantity: number; unitPrice: number }>>([
    { drugId: 1, quantity: 1, unitPrice: 0 },
  ])
  const [notes, setNotes] = useState('')

  useEffect(() => {
    // Get passed data from catalog - check on every location change
    const state = location.state as any
    if (state?.selectedDrug && state?.selectedPharmacy) {
      setSelectedDrug(state.selectedDrug)
      setSelectedPharmacy(state.selectedPharmacy)
      // Initialize with selected drug
      setItems([{
        drugId: state.selectedDrug.id,
        quantity: 1,
        unitPrice: state.selectedDrug.price
      }])
    }
  }, [JSON.stringify(location.state)])

  if (!isAuthenticated || !user) {
    navigate('/login')
    return null
  }

  const handleAddItem = () => {
    setItems([...items, { drugId: 1, quantity: 1, unitPrice: 0 }])
  }

  const handleRemoveItem = (index: number) => {
    setItems(items.filter((_, i) => i !== index))
  }

  const handleItemChange = (index: number, field: string, value: any) => {
    const newItems = [...items]
    newItems[index] = { ...newItems[index], [field]: value }
    setItems(newItems)
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    
    if (items.length === 0) {
      setError('Пожалуйста, добавьте хотя бы один товар в заказ')
      return
    }

    // Validate stock availability on client side
    if (selectedDrug && selectedDrug.availableQuantity) {
      const selectedItem = items.find(item => item.drugId === selectedDrug.id)
      if (selectedItem && selectedItem.quantity > selectedDrug.availableQuantity) {
        setError(`Недостаточно товара "${selectedDrug.name}". Доступно: ${selectedDrug.availableQuantity}, Запрашиваемо: ${selectedItem.quantity}`)
        return
      }
    }

    setLoading(true)
    setError(null)

    try {
      const orderData = {
        items,
        notes,
      }
      console.log('Creating order with data:', orderData)
      const response = await orderService.createOrder(user.id, orderData)
      console.log('Order created successfully:', response)
      navigate('/orders')
    } catch (err: any) {
      console.error('Failed to create order:', err)
      // Show backend validation error if available
      const errorMsg = err.response?.data?.message || err.message || 'Failed to create order'
      setError(errorMsg)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <h2 className="text-3xl font-bold text-gray-900 mb-6">Create New Order</h2>

      {selectedDrug && selectedPharmacy && (
        <div className="bg-blue-50 border border-blue-200 rounded-lg p-4 mb-6">
          <h3 className="text-lg font-semibold text-gray-900 mb-2">Selected Pharmacy & Medicine</h3>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <p className="text-sm text-gray-600">Medicine</p>
              <p className="font-semibold text-gray-900">{selectedDrug.name}</p>
              <p className="text-sm text-gray-600">{selectedDrug.description}</p>
              <p className="text-lg font-bold text-blue-600 mt-2">
                ${typeof selectedDrug.price === 'number' ? selectedDrug.price.toFixed(2) : (parseFloat(selectedDrug.price as any) || 0).toFixed(2)}
              </p>
            </div>
            <div>
              <p className="text-sm text-gray-600">Pharmacy</p>
              <p className="font-semibold text-gray-900">{selectedPharmacy.name}</p>
              <p className="text-sm text-gray-600">{selectedPharmacy.city}</p>
              {selectedPharmacy.phone && (
                <p className="text-sm text-gray-600">☎ {selectedPharmacy.phone}</p>
              )}
            </div>
          </div>
        </div>
      )}

      {error && (
        <div className="bg-red-100 border-l-4 border-red-500 text-red-700 px-4 py-4 rounded mb-4">
          <p className="font-semibold">⚠️ Ошибка</p>
          <p className="text-sm mt-1">{error}</p>
        </div>
      )}

      <form onSubmit={handleSubmit} className="bg-white rounded-lg shadow p-6 space-y-6">
        <div>
          <div className="flex justify-between items-center mb-4">
            <h3 className="text-lg font-medium text-gray-900">Order Items</h3>
            <button
              type="button"
              onClick={handleAddItem}
              className="bg-green-600 hover:bg-green-700 text-white px-4 py-2 rounded text-sm"
            >
              + Add Item
            </button>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-gray-100 border-b">
                <tr>
                  <th className="px-4 py-2 text-left">Drug</th>
                  <th className="px-4 py-2 text-left">Quantity</th>
                  <th className="px-4 py-2 text-left">Unit Price</th>
                  <th className="px-4 py-2 text-left">Total</th>
                  <th className="px-4 py-2 text-left">Action</th>
                </tr>
              </thead>
              <tbody>
                {items.map((item, index) => (
                  <tr key={index} className="border-b">
                    <td className="px-4 py-2">
                      {selectedDrug && item.drugId === selectedDrug.id ? (
                        <div>
                          <p className="font-semibold text-gray-900">{selectedDrug.name}</p>
                          <p className="text-xs text-gray-600">{selectedDrug.description}</p>
                        </div>
                      ) : (
                        <select
                          value={item.drugId}
                          onChange={(e) => handleItemChange(index, 'drugId', parseInt(e.target.value))}
                          className="w-full px-2 py-1 border border-gray-300 rounded"
                        >
                          <option value="1">Amoxicillin 500mg</option>
                          <option value="2">Ibuprofen 400mg</option>
                          <option value="3">Aspirin 100mg</option>
                          <option value="4">Vitamin C 1000mg</option>
                          <option value="5">Vitamin B Complex</option>
                          <option value="6">Lisinopril 10mg</option>
                        </select>
                      )}
                    </td>
                    <td className="px-4 py-2">
                      <div>
                        <input
                          type="number"
                          min="1"
                          max={selectedDrug && item.drugId === selectedDrug.id && selectedDrug.availableQuantity 
                            ? selectedDrug.availableQuantity 
                            : undefined
                          }
                          value={item.quantity}
                          onChange={(e) => handleItemChange(index, 'quantity', parseInt(e.target.value))}
                          className="w-20 px-2 py-1 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"
                        />
                        {selectedDrug && item.drugId === selectedDrug.id && selectedDrug.availableQuantity && 
                          item.quantity > selectedDrug.availableQuantity ? (
                          <p className="text-xs text-red-600 mt-1 font-semibold">
                            ⚠️ Макс: {selectedDrug.availableQuantity}
                          </p>
                        ) : selectedDrug && item.drugId === selectedDrug.id && selectedDrug.availableQuantity ? (
                          <p className="text-xs text-gray-500 mt-1">
                            Доступно: {selectedDrug.availableQuantity}
                          </p>
                        ) : null}
                      </div>
                    </td>
                    <td className="px-4 py-2">
                      <input
                        type="number"
                        step="0.01"
                        value={item.unitPrice}
                        onChange={(e) => handleItemChange(index, 'unitPrice', parseFloat(e.target.value))}
                        className="w-24 px-2 py-1 border border-gray-300 rounded"
                      />
                    </td>
                    <td className="px-4 py-2 font-medium">
                      ${(item.quantity * item.unitPrice).toFixed(2)}
                    </td>
                    <td className="px-4 py-2">
                      <button
                        type="button"
                        onClick={() => handleRemoveItem(index)}
                        className="text-red-600 hover:text-red-900 text-sm"
                      >
                        Remove
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="mt-4 text-right">
            <p className="text-lg font-semibold text-gray-900">
              Total: ${items.reduce((sum, item) => sum + item.quantity * item.unitPrice, 0).toFixed(2)}
            </p>
          </div>
        </div>

        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">Notes</label>
          <textarea
            value={notes}
            onChange={(e) => setNotes(e.target.value)}
            rows={3}
            className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            placeholder="Order notes..."
          />
        </div>

        <div className="flex gap-4">
          <button
            type="submit"
            disabled={loading}
            className="flex-1 bg-blue-600 hover:bg-blue-700 disabled:bg-gray-400 text-white px-6 py-2 rounded transition-colors"
          >
            {loading ? 'Creating...' : 'Create Order'}
          </button>
          <button
            type="button"
            onClick={() => navigate('/orders')}
            className="flex-1 bg-gray-300 hover:bg-gray-400 text-gray-900 px-6 py-2 rounded transition-colors"
          >
            Cancel
          </button>
        </div>
      </form>
    </div>
  )
}
