const fs = require('fs');
const path = require('path');

const dirs = [
  'src/components',
  'src/pages',
  'src/context',
  'src/utils',
];

dirs.forEach(d => fs.mkdirSync(path.join(__dirname, d), { recursive: true }));

const files = {
  'src/utils/api.js': `import axios from 'axios';

const api = axios.create({
  baseURL: '/api',
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = \`Bearer \${token}\`;
  }
  return config;
});

export default api;
`,

  'src/context/AuthContext.jsx': `import React, { createContext, useState, useEffect, useContext } from 'react';
import api from '../utils/api';
import { useNavigate } from 'react-router-dom';

const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    const token = localStorage.getItem('token');
    if (token) {
      // Dummy user parsing for now, ideally fetch profile
      setUser({ username: 'Admin' });
    }
    setLoading(false);
  }, []);

  const login = async (username, password) => {
    try {
      const res = await api.post('/auth/login', { username, password });
      localStorage.setItem('token', res.data.token);
      setUser({ username });
      navigate('/');
      return true;
    } catch (err) {
      console.error(err);
      return false;
    }
  };

  const logout = () => {
    localStorage.removeItem('token');
    setUser(null);
    navigate('/login');
  };

  if (loading) return null;

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
`,

  'src/components/Layout.jsx': `import React from 'react';
import { Outlet, NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { LayoutDashboard, Package, Tags, Warehouse, Users, LogOut, Truck, ShoppingCart } from 'lucide-react';

export default function Layout() {
  const { logout, user } = useAuth();

  const navItems = [
    { path: '/', icon: LayoutDashboard, label: 'Dashboard' },
    { path: '/products', icon: Package, label: 'Products' },
    { path: '/categories', icon: Tags, label: 'Categories' },
    { path: '/warehouses', icon: Warehouse, label: 'Warehouses' },
    { path: '/inventory', icon: Package, label: 'Inventory' },
    { path: '/suppliers', icon: Truck, label: 'Suppliers' },
    { path: '/orders', icon: ShoppingCart, label: 'Orders' },
    { path: '/users', icon: Users, label: 'Users' },
  ];

  return (
    <div className="app-container">
      <aside className="sidebar">
        <div className="sidebar-header">
          <Warehouse size={24} color="var(--primary)" />
          WMS
        </div>
        <nav className="sidebar-nav">
          {navItems.map((item) => (
            <NavLink
              key={item.path}
              to={item.path}
              className={({ isActive }) => \`nav-item \${isActive ? 'active' : ''}\`}
            >
              <item.icon size={20} />
              {item.label}
            </NavLink>
          ))}
        </nav>
      </aside>

      <main className="main-content">
        <header className="topbar">
          <div></div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
            <span style={{ fontWeight: 500 }}>{user?.username}</span>
            <button className="btn btn-danger" onClick={logout}>
              <LogOut size={16} /> Logout
            </button>
          </div>
        </header>
        <div className="page-content">
          <Outlet />
        </div>
      </main>
    </div>
  );
}
`,

  'src/pages/Login.jsx': `import React, { useState } from 'react';
import { useAuth } from '../context/AuthContext';

export default function Login() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const { login } = useAuth();
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    const success = await login(username, password);
    if (!success) setError('Invalid credentials');
  };

  return (
    <div className="auth-container">
      <div className="card auth-card glass">
        <h2 style={{ textAlign: 'center', marginBottom: '2rem' }}>Login to WMS</h2>
        {error && <p style={{ color: 'var(--danger)', marginBottom: '1rem', textAlign: 'center' }}>{error}</p>}
        <form onSubmit={handleSubmit}>
          <div className="input-group">
            <label className="input-label">Username</label>
            <input 
              className="input-field" 
              type="text" 
              value={username} 
              onChange={e => setUsername(e.target.value)} 
              required 
            />
          </div>
          <div className="input-group">
            <label className="input-label">Password</label>
            <input 
              className="input-field" 
              type="password" 
              value={password} 
              onChange={e => setPassword(e.target.value)} 
              required 
            />
          </div>
          <button className="btn btn-primary" style={{ width: '100%' }} type="submit">
            Login
          </button>
        </form>
      </div>
    </div>
  );
}
`,

  'src/pages/Dashboard.jsx': `import React, { useEffect, useState } from 'react';
import api from '../utils/api';
import { Package, Warehouse, Users, ShoppingCart } from 'lucide-react';

export default function Dashboard() {
  const [stats, setStats] = useState({ products: 0, warehouses: 0, users: 0, orders: 0 });

  useEffect(() => {
    // In a real scenario, fetch these from DashboardController
    setStats({ products: 124, warehouses: 5, users: 12, orders: 45 });
  }, []);

  const statCards = [
    { title: 'Total Products', value: stats.products, icon: Package },
    { title: 'Warehouses', value: stats.warehouses, icon: Warehouse },
    { title: 'Users', value: stats.users, icon: Users },
    { title: 'Recent Orders', value: stats.orders, icon: ShoppingCart },
  ];

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Dashboard Overview</h1>
      </div>
      
      <div className="dashboard-grid">
        {statCards.map((stat, i) => (
          <div key={i} className="card stat-card">
            <div className="stat-icon">
              <stat.icon size={24} />
            </div>
            <div className="stat-content">
              <h3>{stat.title}</h3>
              <p>{stat.value}</p>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
`,

  'src/pages/GenericCrudPage.jsx': `import React, { useEffect, useState } from 'react';
import api from '../utils/api';

export default function GenericCrudPage({ title, endpoint }) {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchData();
  }, [endpoint]);

  const fetchData = async () => {
    try {
      const res = await api.get(endpoint);
      setItems(Array.isArray(res.data) ? res.data : (res.data.content || []));
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">{title}</h1>
        <button className="btn btn-primary">+ Add New</button>
      </div>
      
      <div className="table-container">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Details</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan="3">Loading...</td></tr>
            ) : items.length === 0 ? (
              <tr><td colSpan="3">No {title.toLowerCase()} found.</td></tr>
            ) : (
              items.map((item, idx) => (
                <tr key={idx}>
                  <td>{item.id || idx + 1}</td>
                  <td>{item.name || item.username || item.status || '...'}</td>
                  <td>
                    <button className="btn" style={{ color: 'var(--primary)' }}>Edit</button>
                    <button className="btn" style={{ color: 'var(--danger)' }}>Delete</button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
`,

  'src/App.jsx': `import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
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
    </BrowserRouter>
  );
}

export default App;
`
};

Object.keys(files).forEach(file => {
  fs.writeFileSync(path.join(__dirname, file), files[file]);
});

console.log("Scaffolding complete.");
