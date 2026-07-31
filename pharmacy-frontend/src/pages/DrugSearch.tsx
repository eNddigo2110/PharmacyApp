import { useState, useEffect } from 'react';
import drugService, { DrugDTO } from '../services/drugService';
import { Search, Filter, X } from 'lucide-react';

interface DrugSearchProps {
  onDrugSelect?: (drug: DrugDTO) => void;
  title?: string;
}

export default function DrugSearch({ onDrugSelect, title = 'Поиск лекарств' }: DrugSearchProps) {
  const [drugs, setDrugs] = useState<DrugDTO[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Filter states
  const [searchTerm, setSearchTerm] = useState('');
  const [minPrice, setMinPrice] = useState<number | ''>('');
  const [maxPrice, setMaxPrice] = useState<number | ''>('');
  const [manufacturer, setManufacturer] = useState('');
  const [showFilters, setShowFilters] = useState(false);

  useEffect(() => {
    loadDrugs();
  }, []);

  const loadDrugs = async () => {
    try {
      setLoading(true);
      const data = await drugService.getAllDrugs();
      setDrugs(data);
      setError(null);
    } catch (err) {
      setError('Не удалось загрузить лекарства');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = async () => {
    try {
      setLoading(true);
      const data = await drugService.filterDrugs({
        searchTerm: searchTerm || undefined,
        minPrice: minPrice ? Number(minPrice) : undefined,
        maxPrice: maxPrice ? Number(maxPrice) : undefined,
        manufacturer: manufacturer || undefined,
      });
      setDrugs(data);
      setError(null);
    } catch (err) {
      setError('Ошибка при поиске');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const clearFilters = () => {
    setSearchTerm('');
    setMinPrice('');
    setMaxPrice('');
    setManufacturer('');
    loadDrugs();
  };

  const hasActiveFilters = searchTerm || minPrice || maxPrice || manufacturer;

  return (
    <div className="space-y-4">
      <div className="flex justify-between items-center">
        <h2 className="text-2xl font-bold">{title}</h2>
        <button
          onClick={() => setShowFilters(!showFilters)}
          className="flex items-center gap-2 px-4 py-2 bg-blue-100 text-blue-700 rounded hover:bg-blue-200"
        >
          <Filter size={18} />
          Фильтры
        </button>
      </div>

      {/* Search Bar */}
      <div className="flex gap-2">
        <div className="flex-1 relative">
          <input
            type="text"
            placeholder="Поиск по названию или описанию..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            onKeyPress={(e) => e.key === 'Enter' && handleSearch()}
            className="w-full px-4 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
          />
          <Search className="absolute right-3 top-2.5 text-gray-400" size={20} />
        </div>
        <button
          onClick={handleSearch}
          className="px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700"
        >
          Поиск
        </button>
      </div>

      {/* Filters Panel */}
      {showFilters && (
        <div className="bg-gray-50 p-4 rounded-lg border border-gray-200 space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
            {/* Min Price */}
            <div>
              <label className="block text-sm font-semibold mb-2">Мин. цена ($)</label>
              <input
                type="number"
                placeholder="от"
                value={minPrice}
                onChange={(e) => setMinPrice(e.target.value === '' ? '' : Number(e.target.value))}
                className="w-full px-3 py-2 border rounded focus:outline-none focus:ring-2 focus:ring-blue-500"
                min="0"
                step="0.01"
              />
            </div>

            {/* Max Price */}
            <div>
              <label className="block text-sm font-semibold mb-2">Макс. цена ($)</label>
              <input
                type="number"
                placeholder="до"
                value={maxPrice}
                onChange={(e) => setMaxPrice(e.target.value === '' ? '' : Number(e.target.value))}
                className="w-full px-3 py-2 border rounded focus:outline-none focus:ring-2 focus:ring-blue-500"
                min="0"
                step="0.01"
              />
            </div>

            {/* Manufacturer */}
            <div>
              <label className="block text-sm font-semibold mb-2">Производитель</label>
              <input
                type="text"
                placeholder="Производитель"
                value={manufacturer}
                onChange={(e) => setManufacturer(e.target.value)}
                className="w-full px-3 py-2 border rounded focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>

            {/* Buttons */}
            <div className="flex items-end gap-2">
              <button
                onClick={handleSearch}
                className="flex-1 px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 font-semibold"
              >
                Применить
              </button>
              {hasActiveFilters && (
                <button
                  onClick={clearFilters}
                  className="px-4 py-2 bg-gray-400 text-white rounded hover:bg-gray-500"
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
        <div className="text-sm text-gray-600">
          Найдено: <span className="font-semibold">{drugs.length}</span> лекарств
        </div>
      )}

      {error && (
        <div className="p-4 bg-red-50 border border-red-200 rounded text-red-700">
          {error}
        </div>
      )}

      {/* Drugs Grid */}
      {loading ? (
        <div className="text-center py-8">Загрузка...</div>
      ) : drugs.length === 0 ? (
        <div className="text-center py-8 text-gray-500">
          Лекарства не найдены
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {drugs.map((drug) => (
            <div
              key={drug.id}
              className="border rounded-lg p-4 hover:shadow-lg transition-shadow cursor-pointer"
              onClick={() => onDrugSelect?.(drug)}
            >
              <div className="h-full flex flex-col">
                <h3 className="font-semibold text-lg mb-2">{drug.name}</h3>
                <p className="text-sm text-gray-600 mb-3 flex-grow">{drug.description || 'Без описания'}</p>

                <div className="space-y-1 text-sm mb-3">
                  {drug.categoryName && (
                    <p className="text-gray-600">
                      <span className="font-semibold">Категория:</span> {drug.categoryName}
                    </p>
                  )}
                  {drug.manufacturer && (
                    <p className="text-gray-600">
                      <span className="font-semibold">Производитель:</span> {drug.manufacturer}
                    </p>
                  )}
                  {drug.dosage && (
                    <p className="text-gray-600">
                      <span className="font-semibold">Дозировка:</span> {drug.dosage}
                    </p>
                  )}
                </div>

                <div className="flex justify-between items-center pt-3 border-t">
                  <span className="text-xl font-bold text-blue-600">${drug.price?.toFixed(2)}</span>
                  <button
                    onClick={(e) => {
                      e.stopPropagation();
                      onDrugSelect?.(drug);
                    }}
                    className="px-3 py-1 bg-blue-600 text-white text-sm rounded hover:bg-blue-700"
                  >
                    Выбрать
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
