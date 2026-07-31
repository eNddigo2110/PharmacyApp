import apiClient from './api';

export interface DrugDTO {
  id: number;
  name: string;
  description?: string;
  price: number;
  categoryId: number;
  categoryName?: string;
  supplierId: number;
  supplierName?: string;
  expiryDate: string;
  dosage: string;
  manufacturer: string;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface CreateDrugRequest {
  name: string;
  price: number;
  categoryId: number;
  supplierId: number;
  expiryDate: string;
  dosage: string;
  manufacturer: string;
}

export interface PageResponse<T> {
  content: T[];
  pageNumber: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
  first: boolean;
}

class DrugService {
  async getAllDrugs(page: number = 0, size: number = 20): Promise<DrugDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: DrugDTO[] }>(
      '/drugs',
      {
        params: { page, size },
      }
    );
    return response.data.data;
  }

  async getDrugById(id: number): Promise<DrugDTO> {
    const response = await apiClient.get<{ success: boolean; data: DrugDTO }>(`/drugs/${id}`);
    return response.data.data;
  }

  async searchDrugs(term: string): Promise<DrugDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: DrugDTO[] }>(
      '/drugs/search',
      {
        params: { term },
      }
    );
    return response.data.data;
  }

  async getDrugsByCategory(categoryId: number): Promise<DrugDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: DrugDTO[] }>(
      `/drugs/category/${categoryId}`
    );
    return response.data.data;
  }

  async getExpiringDrugs(days: number = 30): Promise<DrugDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: DrugDTO[] }>(
      `/drugs/expiring/${days}`
    );
    return response.data.data;
  }

  async getExpiredDrugs(): Promise<DrugDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: DrugDTO[] }>(
      '/drugs/expired'
    );
    return response.data.data;
  }

  async filterDrugs(params: {
    searchTerm?: string;
    categoryId?: number;
    minPrice?: number;
    maxPrice?: number;
    manufacturer?: string;
  }): Promise<DrugDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: DrugDTO[] }>(
      '/drugs/filter',
      { params }
    );
    return response.data.data;
  }

  async createDrug(data: CreateDrugRequest): Promise<DrugDTO> {
    const response = await apiClient.post<{ success: boolean; data: DrugDTO }>(
      '/drugs',
      data
    );
    return response.data.data;
  }

  async updateDrug(id: number, data: Partial<CreateDrugRequest>): Promise<DrugDTO> {
    const response = await apiClient.put<{ success: boolean; data: DrugDTO }>(
      `/drugs/${id}`,
      data
    );
    return response.data.data;
  }

  async deleteDrug(id: number): Promise<void> {
    await apiClient.delete(`/drugs/${id}`);
  }
}

export default new DrugService();
