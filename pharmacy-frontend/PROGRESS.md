# Frontend Repository

Pharmacy Management System Frontend - React + TypeScript + Vite

## Build Status ✅

- ✅ TypeScript compilation: No errors
- ✅ Vite build: Successfully created dist/ (216.90 KB)
- ✅ All API services configured
- ✅ Login/Register components integrated with backend
- ✅ Dashboard metrics connected to API

## Project Structure

```
src/
├── components/
│   └── Navbar.tsx          - Navigation with user info
├── pages/
│   ├── Home.tsx            - Dashboard with metrics (connected to API)
│   ├── Login.tsx           - Auth page with register/login
│   └── NotFound.tsx        - 404 page
├── services/
│   ├── api.ts              - Axios client with JWT interceptors
│   ├── authService.ts      - Authentication API calls
│   ├── drugService.ts      - Drug management API calls
│   ├── inventoryService.ts - Inventory API calls
│   ├── orderService.ts     - Order management API calls
│   └── pharmacyService.ts  - Pharmacy API calls
├── stores/
│   └── authStore.ts        - Zustand auth store with persistence
├── App.tsx                 - React Router setup with protected routes
├── index.css               - Global Tailwind styles
└── main.tsx                - React entry point
```

## API Integration

All major endpoints integrated:

### Auth Service
- `POST /v1/auth/login` - User login
- `POST /v1/auth/register` - User registration
- `POST /v1/auth/refresh` - Token refresh
- `GET /v1/auth/verify` - Token verification

### Drug Service
- `GET /v1/drugs` - List all drugs (paginated)
- `GET /v1/drugs/{id}` - Get drug details
- `GET /v1/drugs/search` - Search drugs
- `GET /v1/drugs/category/{id}` - Drugs by category
- `GET /v1/drugs/expiring/{days}` - Expiring drugs
- `POST /v1/drugs` - Create drug
- `PUT /v1/drugs/{id}` - Update drug
- `DELETE /v1/drugs/{id}` - Delete drug

### Inventory Service
- `GET /v1/inventory/{id}` - Get inventory item
- `GET /v1/inventory/pharmacy/{id}` - Pharmacy inventory
- `GET /v1/inventory/low-stock` - Low stock items
- `GET /v1/inventory/over-stock` - Overstocked items
- `PUT /v1/inventory/{id}/quantity` - Update quantity
- `POST /v1/inventory` - Create inventory
- `DELETE /v1/inventory/{id}` - Delete inventory

### Order Service
- `GET /v1/orders/{id}` - Get order details
- `GET /v1/orders/user/{id}` - User orders
- `GET /v1/orders/status/{status}` - Orders by status
- `GET /v1/orders/pending/count` - Pending orders count
- `POST /v1/orders/{userId}` - Create order
- `PUT /v1/orders/{id}/status` - Update order status
- `POST /v1/orders/{id}/items` - Add item to order
- `DELETE /v1/orders/{id}` - Delete order

### Pharmacy Service
- `GET /v1/pharmacies` - All pharmacies
- `GET /v1/pharmacies/{id}` - Pharmacy details
- `GET /v1/pharmacies/city` - Pharmacies by city
- `POST /v1/pharmacies` - Create pharmacy
- `PUT /v1/pharmacies/{id}` - Update pharmacy
- `DELETE /v1/pharmacies/{id}` - Delete pharmacy

## Key Features

1. **Authentication**
   - Login & Register forms
   - JWT token management
   - Automatic token refresh on expiry
   - Protected routes

2. **Dashboard (Home)**
   - Real-time metrics fetching
   - Total drugs count
   - Low stock items count
   - Expiring drugs (30 days)
   - Pending orders count
   - Error handling with retry

3. **API Client**
   - Axios interceptors for JWT injection
   - Automatic token refresh on 401
   - Logout on refresh failure
   - Error standardization

4. **State Management**
   - Zustand for auth state
   - localStorage persistence
   - Easy logout functionality

## Running Development Server

```bash
npm install        # Install dependencies
npm run dev        # Start dev server (http://localhost:3000)
npm run build      # Production build
npm run preview    # Preview production build
npm run lint       # ESLint check
```

## Dependencies

- **React 18.2** - UI framework
- **React Router v6** - Routing
- **TypeScript 5.3** - Type safety
- **Vite 5.0** - Build tool
- **Axios** - HTTP client
- **Zustand** - State management
- **Tailwind CSS 3.4** - Styling
- **@stomp/stompjs** - WebSocket support (for future use)

## Next Steps

1. **WebSocket Setup** - Real-time notifications
2. **OAuth2 Google Login** - Third-party authentication
3. **Additional Pages** - Drug list, Inventory, Orders management
4. **E2E Tests** - Playwright tests for critical flows
5. **Deployment** - Docker containerization

## Test Credentials

Once backend is running:
- Create new user via Register form
- Or use admin seeded in database migration

## Build Output

```
dist/
├── index.html                  (0.49 KB)
├── assets/
│   ├── index-BMJw7yfj.css    (2.97 KB gzipped)
│   └── index-d5EFYXh6.js     (71.58 KB gzipped)
```

Total: ~216.90 KB | Gzipped: ~74.55 KB

---

**Status**: ✅ Ready for backend integration & running together
