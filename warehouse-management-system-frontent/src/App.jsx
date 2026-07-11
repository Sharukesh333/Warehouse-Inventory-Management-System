import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ToastProvider } from './context/ToastContext';
import Layout from './components/Layout';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import GenericCrudPage from './pages/GenericCrudPage';

const ProtectedRoute = ({ children }) => {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  return children;
};

function App() {
  return (
    <BrowserRouter>
      <ToastProvider>
        <AuthProvider>
          <Routes>
            <Route path="/login" element={<Login />} />
            <Route path="/" element={<ProtectedRoute><Layout /></ProtectedRoute>}>
              <Route index element={<Dashboard />} />
              <Route path="products" element={<GenericCrudPage title="Products" endpoint="/products" />} />
              <Route path="categories" element={<GenericCrudPage title="Categories" endpoint="/categories" />} />
              <Route path="warehouses" element={<GenericCrudPage title="Warehouses" endpoint="/warehouses" />} />
              <Route path="inventory" element={<GenericCrudPage title="Inventory" endpoint="/inventory" />} />
              <Route path="suppliers" element={<GenericCrudPage title="Suppliers" endpoint="/suppliers" />} />
              <Route path="orders" element={<GenericCrudPage title="Orders" endpoint="/orders" />} />
              <Route path="users" element={<GenericCrudPage title="Users" endpoint="/users" />} />
            </Route>
          </Routes>
        </AuthProvider>
      </ToastProvider>
    </BrowserRouter>
  );
}

export default App;
