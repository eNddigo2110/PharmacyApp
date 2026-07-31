import InventoryDashboard from './InventoryDashboard';
import { BarChart3, Download } from 'lucide-react';

export default function ReportsPage() {
  const handleExportCSV = () => {
    // Placeholder for CSV export
    alert('Экспорт в CSV всё ещё в разработке');
  };

  const handleExportPDF = () => {
    // Placeholder for PDF export
    alert('Экспорт в PDF всё ещё в разработке');
  };

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <div className="flex items-center gap-3">
          <BarChart3 size={32} className="text-blue-600" />
          <h1 className="text-3xl font-bold">Отчеты</h1>
        </div>
        <div className="flex gap-2">
          <button
            onClick={handleExportCSV}
            className="flex items-center gap-2 px-4 py-2 bg-green-600 text-white rounded hover:bg-green-700"
          >
            <Download size={18} />
            CSV
          </button>
          <button
            onClick={handleExportPDF}
            className="flex items-center gap-2 px-4 py-2 bg-red-600 text-white rounded hover:bg-red-700"
          >
            <Download size={18} />
            PDF
          </button>
        </div>
      </div>

      {/* Main Report */}
      <div className="bg-white rounded-lg shadow">
        <InventoryDashboard />
      </div>

      {/* Info Section */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <div className="bg-blue-50 p-6 rounded-lg border border-blue-200">
          <h3 className="font-semibold text-lg mb-3">💡 Подсказка</h3>
          <ul className="space-y-2 text-sm">
            <li>• Регулярно проверяйте товары на низком запасе</li>
            <li>• Убедитесь, что инвентарь обновляется вовремя</li>
            <li>• Используйте фильтры для анализа по аптекам</li>
          </ul>
        </div>

        <div className="bg-green-50 p-6 rounded-lg border border-green-200">
          <h3 className="font-semibold text-lg mb-3">📊 Функции</h3>
          <ul className="space-y-2 text-sm">
            <li>✅ Просмотр статистики инвентаря</li>
            <li>✅ Отслеживание низкого/избыточного запаса</li>
            <li>🔄 Экспорт отчетов (скоро)</li>
          </ul>
        </div>
      </div>
    </div>
  );
}
