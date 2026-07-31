import { useEffect, useState } from 'react';
import inventoryService, { InventoryDTO } from '../services/inventoryService';
import type { InventoryStatusDTO } from '../types/InventoryStatus';
import { Edit2, Trash2, Plus, AlertCircle, AlertTriangle } from 'lucide-react';

export default function InventoryManagement() {
  const [inventory, setInventory] = useState<InventoryDTO[]>([]);
  const [alerts, setAlerts] = useState<InventoryStatusDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [editQuantity, setEditQuantity] = useState<number>(0);
  const [showAlerts, setShowAlerts] = useState(true);

  useEffect(() => {
    loadInventory();
    loadAlerts();
  }, []);

  const loadAlerts = async () => {
    try {
      const data = await inventoryService.getAlertInventory();
      setAlerts(data);
    } catch (err) {
      console.error('Ошибка при загрузке алертов:', err);
    }
  };

  const loadInventory = async () => {
    try {
      const data = await inventoryService.getAllInventory();
      setInventory(data);
      setError(null);
    } catch (err) {
      setError('Не удалось загрузить инвентарь');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleUpdateQuantity = async (id: number) => {
    try {
      await inventoryService.updateQuantity(id, editQuantity);
      setEditingId(null);
      await loadInventory();
    } catch (err) {
      setError('Ошибка при обновлении количества');
      console.error(err);
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Удалить этот товар?')) return;
    try {
      await inventoryService.deleteInventory(id);
      await loadInventory();
    } catch (err) {
      setError('Ошибка при удалении');
      console.error(err);
    }
  };

  if (loading) return <div className="p-6">Загрузка...</div>;

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-3xl font-bold">Управление инвентарем</h1>
        <button className="px-4 py-2 bg-green-600 text-white rounded hover:bg-green-700 flex items-center gap-2">
          <Plus size={20} />
          Добавить товар
        </button>
      </div>

      {error && (
        <div className="p-4 bg-red-50 border border-red-200 rounded text-red-700">
          {error}
        </div>
      )}

      {/* Alerts Section */}
      {alerts.length > 0 && showAlerts && (
        <div className="bg-yellow-50 border-l-4 border-yellow-400 p-4 rounded">
          <div className="flex justify-between items-start mb-3">
            <h2 className="text-lg font-bold text-yellow-900 flex items-center gap-2">
              <AlertTriangle size={24} />
              Уведомления инвентаря ({alerts.length})
            </h2>
            <button
              onClick={() => setShowAlerts(false)}
              className="text-yellow-600 hover:text-yellow-800 font-semibold"
            >
              Скрыть
            </button>
          </div>
          
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            {alerts.map((alert) => (
              <div
                key={alert.inventoryId}
                className={`p-3 rounded border-l-4 ${
                  alert.stockStatus === 'CRITICAL'
                    ? 'bg-red-100 border-red-500 text-red-900'
                    : 'bg-orange-100 border-orange-500 text-orange-900'
                }`}
              >
                <p className="font-semibold text-sm">
                  {alert.stockStatus === 'CRITICAL' ? '🔴' : '🟠'} {alert.drugName}
                </p>
                <p className="text-xs my-1">
                  📍 {alert.pharmacyName} ({alert.pharmacyCity})
                </p>
                <p className="text-xs">
                  Текущий запас: <span className="font-bold">{alert.currentQuantity}</span> / {alert.minThreshold} (мин)
                </p>
                <p className="text-xs mt-2 font-semibold text-yellow-700">
                  💡 {alert.recommendation}
                </p>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Table */}
      <div className="overflow-x-auto border rounded-lg">
        <table className="w-full">
          <thead className="bg-gray-100 border-b">
            <tr>
              <th className="px-4 py-3 text-left text-sm font-semibold">Аптека</th>
              <th className="px-4 py-3 text-left text-sm font-semibold">Лекарство</th>
              <th className="px-4 py-3 text-left text-sm font-semibold">Количество</th>
              <th className="px-4 py-3 text-left text-sm font-semibold">Мин/Макс</th>
              <th className="px-4 py-3 text-left text-sm font-semibold">Статус</th>
              <th className="px-4 py-3 text-left text-sm font-semibold">Действия</th>
            </tr>
          </thead>
          <tbody>
            {inventory.map((item) => (
              <tr key={item.id} className="border-b hover:bg-gray-50">
                <td className="px-4 py-3 text-sm">
                  <div>
                    <p className="font-semibold">{item.pharmacyName}</p>
                    <p className="text-xs text-gray-500">[ID: {item.pharmacyId}]</p>
                  </div>
                </td>
                <td className="px-4 py-3 text-sm">
                  <p className="font-semibold">{item.drugName}</p>
                </td>
                <td className="px-4 py-3 text-sm">
                  {editingId === item.id ? (
                    <input
                      type="number"
                      value={editQuantity}
                      onChange={(e) => setEditQuantity(parseInt(e.target.value))}
                      className="border rounded px-2 py-1 w-20"
                    />
                  ) : (
                    <span className="font-semibold">{item.quantity}</span>
                  )}
                </td>
                <td className="px-4 py-3 text-sm text-gray-600">
                  {item.minThreshold} / {item.maxThreshold}
                </td>
                <td className="px-4 py-3 text-sm">
                  {item.isLowStock ? (
                    <span className="px-3 py-1 bg-red-100 text-red-800 rounded-full text-xs font-semibold">
                      ⚠️ Низкий
                    </span>
                  ) : (
                    <span className="px-3 py-1 bg-green-100 text-green-800 rounded-full text-xs font-semibold">
                      ✅ Норма
                    </span>
                  )}
                </td>
                <td className="px-4 py-3 text-sm">
                  {editingId === item.id ? (
                    <div className="flex gap-2">
                      <button
                        onClick={() => handleUpdateQuantity(item.id)}
                        className="px-2 py-1 bg-blue-600 text-white text-xs rounded hover:bg-blue-700"
                      >
                        Сохранить
                      </button>
                      <button
                        onClick={() => setEditingId(null)}
                        className="px-2 py-1 bg-gray-400 text-white text-xs rounded hover:bg-gray-500"
                      >
                        Отмена
                      </button>
                    </div>
                  ) : (
                    <div className="flex gap-2">
                      <button
                        onClick={() => {
                          setEditingId(item.id);
                          setEditQuantity(item.quantity);
                        }}
                        className="p-1 text-blue-600 hover:bg-blue-50 rounded"
                        title="Редактировать"
                      >
                        <Edit2 size={16} />
                      </button>
                      <button
                        onClick={() => handleDelete(item.id)}
                        className="p-1 text-red-600 hover:bg-red-50 rounded"
                        title="Удалить"
                      >
                        <Trash2 size={16} />
                      </button>
                    </div>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {inventory.length === 0 && (
        <div className="text-center py-8 text-gray-500">
          Нет товаров в инвентаре
        </div>
      )}
    </div>
  );
}
