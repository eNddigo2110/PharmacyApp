import apiClient from './api';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  firstname: string;
  lastname: string;
  password: string;
}

export interface AuthResponse {
  userId: number;
  email: string;
  firstname: string;
  lastname: string;
  role: string;
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
}

class AuthService {
  async register(data: RegisterRequest): Promise<AuthResponse> {
    const response = await apiClient.post<{ success: boolean; data: AuthResponse }>(
      '/auth/register',
      data
    );
    return response.data.data;
  }

  async login(data: LoginRequest): Promise<AuthResponse> {
    const response = await apiClient.post<{ success: boolean; data: AuthResponse }>(
      '/auth/login',
      data
    );
    return response.data.data;
  }

  async refreshToken(refreshToken: string): Promise<string> {
    const response = await apiClient.post<{ success: boolean; data: { accessToken: string } }>(
      '/auth/refresh',
      { refreshToken }
    );
    return response.data.data.accessToken;
  }

  async verifyToken(token: string): Promise<boolean> {
    try {
      const response = await apiClient.get<{ success: boolean }>(
        '/auth/verify',
        {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }
      );
      return response.data.success;
    } catch {
      return false;
    }
  }

  logout(): void {
    // Backend doesn't need logout, just clear local storage
    localStorage.removeItem('auth-store');
  }
}

export default new AuthService();
