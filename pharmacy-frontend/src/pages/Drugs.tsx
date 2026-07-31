import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import drugService from '../services/drugService'
import { useAuthStore } from '../stores/authStore'

interface Drug {
  id: number
  name: string
  description: string
  categoryName?: string
  quantity?: number
  expiryDate: string
  price: number
}

export default function Drugs() {
  const navigate = useNavigate()
  const { isAuthenticated } = useAuthStore()
  const [drugs, setDrugs] = useState<Drug[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    if (!isAuthenticated) {
      navigate('/login')
      return
    }

    const fetchDrugs = async () => {
      try {
        const data = await drugService.getAllDrugs(0, 100)
        setDrugs(data || [])
        setError(null)
      } catch (err) {
        console.error('Failed to fetch drugs:', err)
        setError('Failed to load drugs')
      } finally {
        setLoading(false)
      }
    }

    fetchDrugs()
  }, [isAuthenticated, navigate])

  if (loading) {
    return <div className="max-w-7xl mx-auto px-4 py-8">Loading...</div>
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="flex justify-between items-center mb-6">
        <h2 className="text-3xl font-bold text-gray-900">Drugs</h2>
        <button
          onClick={() => navigate('/drugs/add')}
          className="bg-blue-600 hover:bg-blue-700 text-white px-6 py-2 rounded transition-colors"
        >
          + Add Drug
        </button>
      </div>

      {error && (
        <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
          {error}
        </div>
      )}

      {drugs.length === 0 ? (
        <div className="bg-gray-50 border border-gray-200 rounded px-4 py-8 text-center">
          <p className="text-gray-600">No drugs found. Click "Add Drug" to get started.</p>
        </div>
      ) : (
        <div className="overflow-x-auto">
          <table className="w-full bg-white rounded-lg shadow">
            <thead className="bg-gray-100 border-b">
              <tr>
                <th className="px-6 py-3 text-left text-sm font-medium text-gray-900">Name</th>
                <th className="px-6 py-3 text-left text-sm font-medium text-gray-900">Category</th>
                <th className="px-6 py-3 text-left text-sm font-medium text-gray-900">Dosage</th>
                <th className="px-6 py-3 text-left text-sm font-medium text-gray-900">Expiry Date</th>
                <th className="px-6 py-3 text-left text-sm font-medium text-gray-900">Price</th>
                <th className="px-6 py-3 text-left text-sm font-medium text-gray-900">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y">
              {drugs.map((drug) => (
                <tr key={drug.id} className="hover:bg-gray-50">
                  <td className="px-6 py-4 text-sm text-gray-900">{drug.name}</td>
                  <td className="px-6 py-4 text-sm text-gray-600">{drug.categoryName || 'N/A'}</td>
                  <td className="px-6 py-4 text-sm text-gray-900">{drug.dosage || 'N/A'}</td>
                  <td className="px-6 py-4 text-sm text-gray-600">
                    {new Date(drug.expiryDate).toLocaleDateString()}
                  </td>
                  <td className="px-6 py-4 text-sm text-gray-900">${drug.price.toFixed(2)}</td>
                  <td className="px-6 py-4 text-sm">
                    <button
                      onClick={() => navigate(`/drugs/${drug.id}`)}
                      className="text-blue-600 hover:text-blue-900 mr-3"
                    >
                      Edit
                    </button>
                    <button className="text-red-600 hover:text-red-900">Delete</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
