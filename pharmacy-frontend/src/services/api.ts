import axios, { AxiosInstance, AxiosError } from 'axios';
import { useAuthStore } from '../stores/authStore';

const API_BASE_URL = 'http://localhost:8080/api/v1';

const apiClient: AxiosInstance = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor - add JWT token
apiClient.interceptors.request.use(
  (config) => {
    const token = useAuthStore.getState().token;
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    console.log(`[API] ${config.method?.toUpperCase()} ${config.url}`);
    return config;
  },
  (error) => {
    console.error('[API] Request error:', error);
    return Promise.reject(error);
  }
);

// Response interceptor - handle token refresh/expiry
apiClient.interceptors.response.use(
  (response) => {
    console.log(`[API] Response ${response.status}:`, response.data);
    return response;
  },
  async (error: AxiosError) => {
    console.error(`[API] Error ${error.response?.status}:`, error.response?.data);
    const originalRequest = error.config as any;

    // Don't retry auth endpoints
    const isAuthRequest = originalRequest.url?.includes('/auth/');
    
    // Handle 401/403 Unauthorized (but not on auth endpoints during initial requests)
    if ((error.response?.status === 401 || error.response?.status === 403) && !originalRequest._retry && !isAuthRequest) {
      originalRequest._retry = true;
      const store = useAuthStore.getState();
      
      if (store.token) {
        try {
          // Try to refresh token
          const response = await apiClient.post('/auth/refresh', {
            refreshToken: store.token,
          });
          
          const { accessToken } = response.data.data;
          store.login(accessToken, store.user!);

          // Retry original request with new token
          originalRequest.headers.Authorization = `Bearer ${accessToken}`;
          return apiClient(originalRequest);
        } catch (refreshError) {
          // Refresh failed, logout user
          store.logout();
          window.location.href = '/login';
          return Promise.reject(refreshError);
        }
      }
    }

    return Promise.reject(error);
  }
);

export default apiClient;
