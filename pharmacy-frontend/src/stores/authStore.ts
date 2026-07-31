import { create } from 'zustand'
import { persist } from 'zustand/middleware'

export interface User {
  id: number
  email: string
  firstname: string
  lastname: string
  role: 'ADMIN' | 'PHARMACIST' | 'WAREHOUSE_MANAGER' | 'CUSTOMER'
}

interface AuthStore {
  isAuthenticated: boolean
  user: User | null
  token: string | null
  login: (token: string, user: User) => void
  logout: () => void
  setUser: (user: User) => void
}

export const useAuthStore = create<AuthStore>()(
  persist(
    (set) => ({
      isAuthenticated: false,
      user: null,
      token: null,
      login: (token: string, user: User) =>
        set({ isAuthenticated: true, token, user }),
      logout: () =>
        set({ isAuthenticated: false, user: null, token: null }),
      setUser: (user: User) => set({ user }),
    }),
    {
      name: 'auth-store',
    }
  )
)
