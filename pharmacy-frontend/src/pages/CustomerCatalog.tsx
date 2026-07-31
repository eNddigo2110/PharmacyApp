import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../services/api'
import { Search, Filter, X, ShoppingCart } from 'lucide-react'

interface InventoryItem {
  id: number
  pharmacyId: number
  pharmacyName: string
  pharmacyCity: string
  pharmacyAddress: string
  pharmacyPhone: string
  drugId: number
  drugName: string
  drugDescription: string
  drugPrice: number
  quantity: number
  minThreshold: number
  maxThreshold: number
  isLowStock: boolean
  lastUpdated: string
  createdAt: string
}

export default function CustomerCatalog() {
  const navigate = useNavigate()
  const [inventory, setInventory] = useState<InventoryItem[]>([])
  const [filteredInventory, setFilteredInventory] = useState<InventoryItem[]>([])
  const [searchDrug, setSearchDrug] = useState('')
  const [minPrice, setMinPrice] = useState<number | ''>('')
  const [maxPrice, setMaxPrice] = useState<number | ''>('')
  const [selectedCity, setSelectedCity] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [cities, setCities] = useState<string[]>([])
  const [showFilters, setShowFilters] = useState(false)

  useEffect(() => {
    fetchInventory()
  }, [])

  useEffect(() => {
    filterInventory()
  }, [inventory, searchDrug, selectedCity])

  const fetchInventory = async () => {
    try {
      setLoading(true)
      const response = await api.get('/inventory/all')
      const items = response.data.data || response.data || []
      console.log('Inventory data from API:', items)
      if (items && items.length > 0) {
        console.log('First item structure:', items[0])
      }
      setInventory(items)

      // Extract unique cities (will need drug endpoint for this)
      const uniqueCities: string[] = []
      setCities(uniqueCities.sort())
    } catch (err: any) {
      console.error('Failed to fetch inventory:', err)
      setError('Failed to load catalog')
    } finally {
      setLoading(false)
    }
  }

  const filterInventory = () => {
    let filtered = inventory

    // Filter by drug name
    if (searchDrug.trim()) {
      filtered = filtered.filter((item) =>
        item.drugName?.toLowerCase().includes(searchDrug.toLowerCase()) ||
        item.drugDescription?.toLowerCase().includes(searchDrug.toLowerCase())
      )
    }

    // Filter by price range
    if (minPrice !== '' || maxPrice !== '') {
      filtered = filtered.filter((item) => {
        const price = item.drugPrice
        if (minPrice !== '' && price < minPrice) return false
        if (maxPrice !== '' && price > maxPrice) return false
        return true
      })
    }

    // Filter by city
    if (selectedCity) {
      filtered = filtered.filter((item) =>
        item.pharmacyCity?.toLowerCase() === selectedCity.toLowerCase()
      )
    }

    // Filter out of stock items
    filtered = filtered.filter((item) => item.quantity > 0)

    setFilteredInventory(filtered)
  }

  const clearFilters = () => {
    setSearchDrug('')
    setMinPrice('')
    setMaxPrice('')
    setSelectedCity('')
  }

  const hasActiveFilters = searchDrug || minPrice || maxPrice || selectedCity

  const handleAddToCart = (item: InventoryItem) => {
    // Safely parse price
    let price = 0
    if (item.drugPrice) {
      const priceNum = typeof item.drugPrice === 'string' ? parseFloat(item.drugPrice) : item.drugPrice
      price = isNaN(priceNum as any) ? 0 : priceNum
    }
    
    // Reconstruct objects for AddOrder component
    const drug = {
      id: item.drugId,
      name: item.drugName,
      price: price,
      description: item.drugDescription,
      availableQuantity: item.quantity // Pass available quantity to AddOrder
    }
    const pharmacy = {
      id: item.pharmacyId,
      name: item.pharmacyName,
      city: item.pharmacyCity,
      phone: item.pharmacyPhone
    }
    navigate('/orders/add', {
      state: { selectedDrug: drug, selectedPharmacy: pharmacy, inventoryId: item.id },
    })
  }

  if (loading) {
    return (
      <div className="text-center py-12">
        <div className="inline-block">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
        </div>
        <p className="mt-4 text-gray-600">Загрузка каталога...</p>
      </div>
    )
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-50 py-8 px-4">
      <div className="max-w-7xl mx-auto space-y-6">
        {/* Header */}
        <div className="text-center mb-8">
          <h1 className="text-4xl font-bold text-gray-900 mb-2">💊 Каталог лекарств</h1>
          <p className="text-gray-600">Найдите нужное лекарство в нашей аптеке</p>
        </div>

        {error && (
          <div className="p-4 bg-red-50 border border-red-200 rounded-lg text-red-700">
            {error}
          </div>
        )}

        {/* Filters */}
        <div className="bg-white rounded-lg shadow-md p-6">
          <div className="flex gap-2 mb-4">
            <div className="flex-1 relative">
              <input
                type="text"
                value={searchDrug}
                onChange={(e) => setSearchDrug(e.target.value)}
                onKeyPress={(e) => e.key === 'Enter' && filterInventory()}
                placeholder="Поиск по названию или описанию..."
                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              />
              <Search className="absolute right-3 top-3.5 text-gray-400" size={20} />
            </div>
            <button
              onClick={() => setShowFilters(!showFilters)}
              className="flex items-center gap-2 px-4 py-3 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition-colors"
            >
              <Filter size={20} />
              <span className="hidden sm:inline">Фильтры</span>
            </button>
          </div>

          {/* Advanced Filters Panel */}
          {showFilters && (
            <div className="bg-gray-50 p-4 rounded-lg border border-gray-200 space-y-4">
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
                {/* Min Price */}
                <div>
                  <label className="block text-sm font-semibold mb-2 text-gray-700">Мин. цена ($)</label>
                  <input
                    type="number"
                    placeholder="от"
                    value={minPrice}
                    onChange={(e) => setMinPrice(e.target.value === '' ? '' : Number(e.target.value))}
                    className="w-full px-3 py-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"
                    min="0"
                    step="0.01"
                  />
                </div>

                {/* Max Price */}
                <div>
                  <label className="block text-sm font-semibold mb-2 text-gray-700">Макс. цена ($)</label>
                  <input
                    type="number"
                    placeholder="до"
                    value={maxPrice}
                    onChange={(e) => setMaxPrice(e.target.value === '' ? '' : Number(e.target.value))}
                    className="w-full px-3 py-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"
                    min="0"
                    step="0.01"
                  />
                </div>

                {/* City Filter */}
                <div>
                  <label className="block text-sm font-semibold mb-2 text-gray-700">Город</label>
                  <select
                    value={selectedCity}
                    onChange={(e) => setSelectedCity(e.target.value)}
                    className="w-full px-3 py-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"
                  >
                    <option value="">Все города</option>
                    {cities.map((city) => (
                      <option key={city} value={city}>
                        {city}
                      </option>
                    ))}
                  </select>
                </div>

                {/* Buttons */}
                <div className="flex items-end gap-2">
                  <button
                    onClick={filterInventory}
                    className="flex-1 px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 font-semibold transition-colors"
                  >
                    Применить
                  </button>
                  {hasActiveFilters && (
                    <button
                      onClick={clearFilters}
                      className="px-4 py-2 bg-gray-400 text-white rounded hover:bg-gray-500 transition-colors"
                      title="Очистить фильтры"
                    >
                      <X size={20} />
                    </button>
                  )}
                </div>
              </div>
            </div>
          )}

          {/* Results Info */}
          {hasActiveFilters && (
            <div className="text-sm text-gray-600 mt-4">
              Найдено: <span className="font-semibold">{filteredInventory.length}</span> товаров
            </div>
          )}
        </div>
        {/* Results */}
        {filteredInventory.length === 0 ? (
          <div className="bg-blue-50 border border-blue-200 rounded-lg p-8 text-center">
            <p className="text-blue-800 text-lg">
              {hasActiveFilters ? 'Товары не найдены. Попробуйте изменить параметры поиска.' : 'Товары недоступны'}
            </p>
          </div>
        ) : (
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
            {filteredInventory.map((item) => (
              <div
                key={item.id}
                className="bg-white rounded-lg shadow-md hover:shadow-lg hover:scale-105 transition-all overflow-hidden"
              >
                {/* Card Header */}
                <div className="h-32 bg-gradient-to-r from-blue-100 to-indigo-100 p-4 flex items-end">
                  <h3 className="font-bold text-lg text-gray-900 line-clamp-2">{item.drugName}</h3>
                </div>

                {/* Card Body */}
                <div className="p-4 space-y-2">
                  <p className="text-sm text-gray-600 line-clamp-2">{item.drugDescription || 'Без описания'}</p>
                  
                  <div className="flex items-center justify-between pt-2 border-t border-gray-200">
                    <div>
                      <p className="text-xs text-gray-500">Получить в</p>
                      <p className="text-sm font-semibold text-gray-900">{item.pharmacyName}</p>
                      <p className="text-xs text-gray-600">{item.pharmacyCity}</p>
                    </div>
                    <div className="text-right">
                      {item.isLowStock ? (
                        <span className="inline-block px-2 py-1 bg-yellow-100 text-yellow-700 rounded text-xs font-semibold">
                          ⚠️ Мало
                        </span>
                      ) : (
                        <span className="inline-block px-2 py-1 bg-green-100 text-green-700 rounded text-xs font-semibold">
                          ✅ На складе
                        </span>
                      )}
                    </div>
                  </div>
                </div>

                {/* Card Footer */}
                <div className="border-t border-gray-200 p-4 flex justify-between items-center">
                  <div>
                    <p className="text-xs text-gray-500">Цена</p>
                    <p className="text-2xl font-bold text-blue-600">
                      ${item.drugPrice ? (typeof item.drugPrice === 'string' ? parseFloat(item.drugPrice) : item.drugPrice).toFixed(2) : '0.00'}
                    </p>
                  </div>
                  <button
                    onClick={() => handleAddToCart(item)}
                    className="p-3 bg-blue-600 text-white rounded-full hover:bg-blue-700 transition-colors hover:scale-110 transform"
                    title="Добавить в заказ"
                  >
                    <ShoppingCart size={20} />
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}

        {/* Info Section */}
        <div className="bg-white rounded-lg shadow-md p-6 mt-8">
          <h2 className="text-xl font-bold text-gray-900 mb-4">💡 Как заказать?</h2>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <ol className="space-y-2 text-gray-700">
              <li><span className="font-semibold text-blue-600">1.</span> Найдите нужное лекарство</li>
              <li><span className="font-semibold text-blue-600">2.</span> Используйте фильтры по цене/городу</li>
              <li><span className="font-semibold text-blue-600">3.</span> Нажмите корзину для заказа</li>
              <li><span className="font-semibold text-blue-600">4.</span> Завершите оформление</li>
            </ol>
            <div className="bg-blue-50 p-4 rounded-lg border border-blue-200">
              <p className="text-sm text-gray-700">
                📦 <span className="font-semibold">Быстрая доставка</span> - получите заказ в выбранной аптеке<br/>
                💳 <span className="font-semibold">Безопасные платежи</span> - защита ваших данных<br/>
                ⭐ <span className="font-semibold">Качественные товары</span> - только проверенные лекарства
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
