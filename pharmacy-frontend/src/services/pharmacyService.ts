import apiClient from './api';

export interface PharmacyDTO {
  id: number;
  name: string;
  address: string;
  city: string;
  phone: string;
  email: string;
  latitude: number;
  longitude: number;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface CreatePharmacyRequest {
  name: string;
  address: string;
  city: string;
  phone: string;
  email: string;
  latitude: number;
  longitude: number;
}

class PharmacyService {
  async getAllPharmacies(): Promise<PharmacyDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: PharmacyDTO[] }>(
      '/pharmacies'
    );
    return response.data.data;
  }

  async getPharmacyById(id: number): Promise<PharmacyDTO> {
    const response = await apiClient.get<{ success: boolean; data: PharmacyDTO }>(
      `/pharmacies/${id}`
    );
    return response.data.data;
  }

  async getPharmaciesByCity(city: string): Promise<PharmacyDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: PharmacyDTO[] }>(
      '/pharmacies/city',
      {
        params: { city },
      }
    );
    return response.data.data;
  }

  async searchPharmacies(term: string): Promise<PharmacyDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: PharmacyDTO[] }>(
      '/pharmacies/search',
      {
        params: { term },
      }
    );
    return response.data.data;
  }

  async createPharmacy(data: CreatePharmacyRequest): Promise<PharmacyDTO> {
    const response = await apiClient.post<{ success: boolean; data: PharmacyDTO }>(
      '/pharmacies',
      data
    );
    return response.data.data;
  }

  async updatePharmacy(id: number, data: Partial<CreatePharmacyRequest>): Promise<PharmacyDTO> {
    const response = await apiClient.put<{ success: boolean; data: PharmacyDTO }>(
      `/pharmacies/${id}`,
      data
    );
    return response.data.data;
  }

  async deletePharmacy(id: number): Promise<void> {
    await apiClient.delete(`/pharmacies/${id}`);
  }
}

export default new PharmacyService();
