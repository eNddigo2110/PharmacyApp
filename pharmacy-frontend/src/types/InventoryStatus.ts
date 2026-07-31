/**
 * Detailed inventory status DTO
 * Includes alerts, demand tracking, and admin recommendations
 */
export interface InventoryStatusDTO {
  inventoryId: number
  drugId: number
  drugName: string
  pharmacyId: number
  pharmacyName: string
  pharmacyCity: string
  
  // Current status
  currentQuantity: number
  minThreshold: number
  maxThreshold: number
  
  // Alert flags
  isLowStock: boolean
  isOutOfStock: boolean
  isOverstock: boolean
  
  // Demand info
  recentOrderCount: number
  stockStatus: 'CRITICAL' | 'LOW' | 'NORMAL' | 'HIGH'
  
  // Admin recommendation
  recommendation: string
  
  lastUpdated: string
  createdAt: string
}
