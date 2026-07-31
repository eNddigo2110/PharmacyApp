import { useEffect, useState } from 'react';
import inventoryService, { InventoryReportDTO } from '../services/inventoryService';
import { AlertCircle } from 'lucide-react';

export default function InventoryDashboard() {
  const [report, setReport] = useState<InventoryReportDTO | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    loadReport();
  }, []);

  const loadReport = async () => {
    try {
      const data = await inventoryService.getInventoryReport();
      setReport(data);
      setError(null);
    } catch (err) {
      setError('Не удалось загрузить отчет');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <div className="p-6">Загрузка...</div>;
  if (error) return <div className="p-6 text-red-600">{error}</div>;
  if (!report) return null;

  const stats = [
    {
      label: 'Всего товаров',
      value: report.totalItems,
      icon: '📦',
      color: 'bg-blue-50',
    },
    {
      label: 'На низком запасе',
      value: report.lowStockCount,
      icon: '⚠️',
      color: 'bg-red-50',
      highlight: report.lowStockCount > 0,
    },
    {
      label: 'В избытке',
      value: report.overStockCount,
      icon: '📈',
      color: 'bg-yellow-50',
    },
    {
      label: 'Норма',
      value: report.normalStockCount,
      icon: '✅',
      color: 'bg-green-50',
    },
    {
      label: 'Стоимость инвентаря',
      value: `$${report.totalInventoryValue.toFixed(2)}`,
      icon: '💰',
      color: 'bg-purple-50',
    },
    {
      label: 'Среднее количество',
      value: report.averageQuantity,
      icon: '📊',
      color: 'bg-indigo-50',
    },
  ];

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-3xl font-bold">Статистика инвентаря</h1>
        <button
          onClick={loadReport}
          className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
        >
          Обновить
        </button>
      </div>

      {/* Warning for low stock */}
      {report.lowStockCount > 0 && (
        <div className="p-4 bg-red-50 border border-red-200 rounded-lg flex items-start gap-3">
          <AlertCircle className="text-red-600 mt-1 flex-shrink-0" size={20} />
          <div>
            <h3 className="font-semibold text-red-800">⚠️ {report.lowStockCount} товаров на низком запасе</h3>
            <p className="text-sm text-red-700">Требуется пополнение запасов</p>
          </div>
        </div>
      )}

      {/* Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {stats.map((stat, idx) => (
          <div key={idx} className={`${stat.color} p-6 rounded-lg border border-gray-200`}>
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm text-gray-600">{stat.label}</p>
                <p className={`text-2xl font-bold ${stat.highlight ? 'text-red-600' : 'text-gray-900'}`}>
                  {stat.value}
                </p>
              </div>
              <span className="text-3xl">{stat.icon}</span>
            </div>
          </div>
        ))}
      </div>

      {/* Additional Info */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <div className="bg-gray-50 p-6 rounded-lg border border-gray-200">
          <h3 className="font-semibold text-lg mb-3">Сводка</h3>
          <div className="space-y-2 text-sm">
            <p>📍 Аптек: <span className="font-semibold">{report.pharmaciesCount}</span></p>
            <p>💊 Лекарств: <span className="font-semibold">{report.drugsCount}</span></p>
            <p>📦 Макс.кол-во: <span className="font-semibold">{report.maxQuantity} шт</span></p>
            <p>📦 Мин.кол-во: <span className="font-semibold">{report.minQuantity} шт</span></p>
            <p>📊 Всего шт: <span className="font-semibold">{report.totalQuantity}</span></p>
          </div>
        </div>

        <div className="bg-blue-50 p-6 rounded-lg border border-blue-200">
          <h3 className="font-semibold text-lg mb-3">Статус запасов</h3>
          <div className="space-y-3">
            <div className="flex items-center gap-2">
              <div className="w-4 h-4 bg-red-500 rounded"></div>
              <span className="text-sm">Низкий: {((report.lowStockCount / report.totalItems) * 100).toFixed(1)}%</span>
            </div>
            <div className="flex items-center gap-2">
              <div className="w-4 h-4 bg-green-500 rounded"></div>
              <span className="text-sm">Норма: {((report.normalStockCount / report.totalItems) * 100).toFixed(1)}%</span>
            </div>
            <div className="flex items-center gap-2">
              <div className="w-4 h-4 bg-yellow-500 rounded"></div>
              <span className="text-sm">Избыток: {((report.overStockCount / report.totalItems) * 100).toFixed(1)}%</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
