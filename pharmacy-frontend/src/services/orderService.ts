import apiClient from './api';

export interface OrderItemDTO {
  id: number;
  orderId: number;
  drugId: number;
  drugName?: string;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
  createdAt: string;
}

export interface OrderDTO {
  id: number;
  userId: number;
  userEmail?: string;
  orderDate: string;
  status: 'PENDING' | 'CONFIRMED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED';
  totalPrice: number;
  notes?: string;
  items?: OrderItemDTO[];
  createdAt: string;
  updatedAt: string;
}

export interface CreateOrderRequest {
  items: Array<{
    drugId: number;
    quantity: number;
    unitPrice: number;
  }>;
  notes?: string;
}

export interface AddOrderItemRequest {
  drugId: number;
  quantity: number;
  unitPrice: number;
}

class OrderService {
  async getOrderById(id: number): Promise<OrderDTO> {
    const response = await apiClient.get<{ success: boolean; data: OrderDTO }>(
      `/orders/${id}`
    );
    return response.data.data;
  }

  async getUserOrders(userId: number): Promise<OrderDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: OrderDTO[] }>(
      `/orders/user/${userId}`
    );
    return response.data.data;
  }

  async getAllOrders(): Promise<OrderDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: OrderDTO[] }>(
      `/orders/admin/all`
    );
    return response.data.data;
  }

  async getOrdersByStatus(status: string): Promise<OrderDTO[]> {
    const response = await apiClient.get<{ success: boolean; data: OrderDTO[] }>(
      `/orders/status/${status}`
    );
    return response.data.data;
  }

  async getPendingOrdersCount(): Promise<number> {
    const response = await apiClient.get<{ success: boolean; data: number }>(
      '/orders/pending/count'
    );
    return response.data.data;
  }

  async createOrder(userId: number, data: CreateOrderRequest): Promise<OrderDTO> {
    const response = await apiClient.post<{ success: boolean; data: OrderDTO }>(
      `/orders/${userId}`,
      data
    );
    return response.data.data;
  }

  async updateOrderStatus(
    orderId: number,
    status: 'PENDING' | 'CONFIRMED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED'
  ): Promise<OrderDTO> {
    const response = await apiClient.put<{ success: boolean; data: OrderDTO }>(
      `/orders/${orderId}/status?status=${status}`
    );
    return response.data.data;
  }

  async addItemToOrder(
    orderId: number,
    data: AddOrderItemRequest
  ): Promise<OrderDTO> {
    const response = await apiClient.post<{ success: boolean; data: OrderDTO }>(
      `/orders/${orderId}/items`,
      data
    );
    return response.data.data;
  }

  async deleteOrder(id: number): Promise<void> {
    await apiClient.delete(`/orders/${id}`);
  }
}

export default new OrderService();
