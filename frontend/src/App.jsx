import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import Layout from './layouts/Layout';

import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import Products from './pages/Products';
import Categories from './pages/Categories';
import Suppliers from './pages/Suppliers';
import PurchaseOrders from './pages/PurchaseOrders';
import Sales from './pages/Sales';
import StockMovements from './pages/StockMovements';
import Alerts from './pages/Alerts';
import Users from './pages/Users';
import Profile from './pages/Profile';

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          {/* Public Route */}
          <Route path="/login" element={<Login />} />

          {/* Protected Routes inside Layout */}
          <Route element={<ProtectedRoute />}>
            <Route
              path="/*"
              element={
                <Layout>
                  <Routes>
                    <Route path="/" element={<Navigate to="/dashboard" replace />} />
                    
                    {/* Admin & Manager Only */}
                    <Route element={<ProtectedRoute allowedRoles={['ROLE_ADMIN', 'ROLE_MANAGER']} />}>
                      <Route path="/dashboard" element={<Dashboard />} />
                      <Route path="/purchase-orders" element={<PurchaseOrders />} />
                      <Route path="/alerts" element={<Alerts />} />
                    </Route>

                    {/* Admin Only */}
                    <Route element={<ProtectedRoute allowedRoles={['ROLE_ADMIN']} />}>
                      <Route path="/users" element={<Users />} />
                    </Route>

                    {/* Accessible to ALL Logged In Roles (ADMIN, MANAGER, STAFF) */}
                    <Route path="/products" element={<Products />} />
                    <Route path="/categories" element={<Categories />} />
                    <Route path="/suppliers" element={<Suppliers />} />
                    <Route path="/sales" element={<Sales />} />
                    <Route path="/stock-movements" element={<StockMovements />} />
                    <Route path="/profile" element={<Profile />} />

                    <Route path="*" element={<Navigate to="/products" replace />} />
                  </Routes>
                </Layout>
              }
            />
          </Route>
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}

export default App;
