import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom'
import Navbar from './components/Navbar'
import ErrorBoundary from './components/ErrorBoundary'
import { useAuthStore } from './stores/authStore'

// Pages
import Home from './pages/Home'
import Login from './pages/Login'
import ForgotPassword from './pages/ForgotPassword'
import ResetPassword from './pages/ResetPassword'
import GoogleAuthCallback from './pages/GoogleAuthCallback'
import Drugs from './pages/Drugs'
import AddDrug from './pages/AddDrug'
import Inventory from './pages/Inventory'
import AddInventory from './pages/AddInventory'
import Orders from './pages/Orders'
import AddOrder from './pages/AddOrder'
import OrderDetails from './pages/OrderDetails'
import AdminApprovalPanel from './pages/AdminApprovalPanel'
import CustomerCatalog from './pages/CustomerCatalog'
import NotFound from './pages/NotFound'
import InventoryDashboard from './pages/InventoryDashboard'
import InventoryManagement from './pages/InventoryManagement'
import DrugSearch from './pages/DrugSearch'
import ReportsPage from './pages/ReportsPage'

function App() {
  const { isAuthenticated, user } = useAuthStore()

  // Role-based access control
  const ProtectedRoute = ({ element, requiredRole }: { element: React.ReactNode; requiredRole?: string }) => {
    if (!isAuthenticated) {
      return <Navigate to="/login" />
    }
    if (requiredRole && user?.role !== requiredRole) {
      return <Navigate to="/" />
    }
    return element
  }

  return (
    <ErrorBoundary>
      <Router>
        <div className="min-h-screen bg-gray-50">
          {isAuthenticated && <Navbar />}
          <Routes>
            <Route path="/" element={isAuthenticated ? <Home /> : <Navigate to="/login" />} />
            
            {/* Admin only routes */}
            <Route path="/admin/approvals" element={<ProtectedRoute element={<AdminApprovalPanel />} requiredRole="ADMIN" />} />
            <Route path="/drugs" element={<ProtectedRoute element={<Drugs />} requiredRole="ADMIN" />} />
            <Route path="/drugs/add" element={<ProtectedRoute element={<AddDrug />} requiredRole="ADMIN" />} />
            <Route path="/drugs/search" element={<ProtectedRoute element={<DrugSearch />} requiredRole="ADMIN" />} />
            <Route path="/inventory" element={<ProtectedRoute element={<Inventory />} requiredRole="ADMIN" />} />
            <Route path="/inventory/add" element={<ProtectedRoute element={<AddInventory />} requiredRole="ADMIN" />} />
            <Route path="/inventory/dashboard" element={<ProtectedRoute element={<InventoryDashboard />} requiredRole="ADMIN" />} />
            <Route path="/inventory/management" element={<ProtectedRoute element={<InventoryManagement />} requiredRole="ADMIN" />} />
            <Route path="/reports" element={<ProtectedRoute element={<ReportsPage />} requiredRole="ADMIN" />} />
            
            {/* Customer routes */}
            <Route path="/catalog" element={<ProtectedRoute element={<CustomerCatalog />} requiredRole="CUSTOMER" />} />
            
            {/* Shared routes */}
            <Route path="/orders/add" element={isAuthenticated ? <AddOrder /> : <Navigate to="/login" />} />
            <Route path="/orders/:id" element={isAuthenticated ? <OrderDetails /> : <Navigate to="/login" />} />
            <Route path="/orders" element={isAuthenticated ? <Orders /> : <Navigate to="/login" />} />
            
            <Route path="/login" element={!isAuthenticated ? <Login /> : <Navigate to="/" />} />
            <Route path="/forgot-password" element={!isAuthenticated ? <ForgotPassword /> : <Navigate to="/" />} />
            <Route path="/reset-password" element={!isAuthenticated ? <ResetPassword /> : <Navigate to="/" />} />
            <Route path="/auth/callback" element={<GoogleAuthCallback />} />
            <Route path="*" element={<NotFound />} />
          </Routes>
        </div>
      </Router>
    </ErrorBoundary>
  )
}

export default App
