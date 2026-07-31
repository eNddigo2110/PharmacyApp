import apiClient from './api'
import type { InventoryStatusDTO } from '../types/InventoryStatus'

export interface InventoryDTO {
  id: number;
  pharmacyId: number;
  pharmacyName?: string;
  drugId: number;
  drugName?: string;
  quantity: number;
  minThreshold: number;
  maxThreshold: number;
  lastUpdated: string;
  createdAt: string;
  isLowStock: boolean;
}

export interface CreateInventoryRequest {
  pharmacyId: number;
  drugId: number;
  quantity: number;
  minThreshold: number;
  maxThreshold: number;
}

export interface InventoryReportDTO {
  totalItems: number;
  lowStockCount: number;
  overStockCount: number;
  normalStockCount: number;
  totalInventoryValue: number;
  totalQuantity: number;
  averageQuantity: number;
  pharmaciesCount: number;
  drugsCount: number;
  maxQuantity: number;
  minQuantity: number;
}

class InventoryService {
  async getInventoryById(id: number): Promise<InventoryDTO> {
    const response = await apiClient.get<{ success: boolean; data: InventoryDTO }>(
      `/inventory/${id}`
    );
    return response.data.data;
  }

  async getAllInventory(): Promise<InventoryDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: InventoryDTO[] }>(
      '/inventory/all'
    );
    return response.data.data;
  }

  async getInventoryByPharmacy(pharmacyId: number): Promise<InventoryDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: InventoryDTO[] }>(
      `/inventory/pharmacy/${pharmacyId}`
    );
    return response.data.data;
  }

  async getLowStockItems(): Promise<InventoryDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: InventoryDTO[] }>(
      '/inventory/low-stock'
    );
    return response.data.data;
  }

  async getLowStockByPharmacy(pharmacyId: number): Promise<InventoryDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: InventoryDTO[] }>(
      `/inventory/pharmacy/${pharmacyId}/low-stock`
    );
    return response.data.data;
  }

  async getOverStockItems(): Promise<InventoryDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: InventoryDTO[] }>(
      '/inventory/over-stock'
    );
    return response.data.data;
  }

  async getAvailableLocations(drugId: number): Promise<InventoryDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: InventoryDTO[] }>(
      `/inventory/drug/${drugId}/available`
    );
    return response.data.data;
  }

  async createInventory(data: CreateInventoryRequest): Promise<InventoryDTO> {
    const response = await apiClient.post<{ success: boolean; data: InventoryDTO }>(
      '/inventory',
      data
    );
    return response.data.data;
  }

  async updateQuantity(
    inventoryId: number,
    newQuantity: number
  ): Promise<InventoryDTO> {
    const response = await apiClient.put<{ success: boolean; data: InventoryDTO }>(
      `/inventory/${inventoryId}/quantity?quantity=${newQuantity}`
    );
    return response.data.data;
  }

  async getInventoryReport(): Promise<InventoryReportDTO> {
    const response = await apiClient.get<{ success: boolean; data: InventoryReportDTO }>(
      '/inventory/report/summary'
    );
    return response.data.data;
  }

  /**
   * Get detailed inventory status with alerts and demand info
   */
  async getInventoryStatus(): Promise<InventoryStatusDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: InventoryStatusDTO[] }>(
      '/inventory/status'
    );
    return response.data.data;
  }

  async getInventoryStatusById(inventoryId: number): Promise<InventoryStatusDTO> {
    const response = await apiClient.get<{ success: boolean; data: InventoryStatusDTO }>(
      `/inventory/status/${inventoryId}`
    );
    return response.data.data;
  }

  /**
   * Get alert inventory - items with low or no stock
   */
  async getAlertInventory(): Promise<InventoryStatusDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: InventoryStatusDTO[] }>(
      '/inventory/alerts'
    );
    return response.data.data;
  }

  async deleteInventory(id: number): Promise<void> {
    await apiClient.delete(`/inventory/${id}`);
  }
}

export default new InventoryService();
