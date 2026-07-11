import React, { useState } from 'react';
import { NavLink, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import {
  Boxes,
  LayoutDashboard,
  LogOut,
  Menu,
  Package,
  ShoppingCart,
  Tags,
  Truck,
  Users,
  Warehouse,
  X,
} from 'lucide-react';

const navItems = [
  { path: '/', icon: LayoutDashboard, label: 'Dashboard' },
  { path: '/products', icon: Package, label: 'Products' },
  { path: '/categories', icon: Tags, label: 'Categories' },
  { path: '/warehouses', icon: Warehouse, label: 'Warehouses' },
  { path: '/inventory', icon: Boxes, label: 'Inventory' },
  { path: '/suppliers', icon: Truck, label: 'Suppliers' },
  { path: '/orders', icon: ShoppingCart, label: 'Orders' },
  { path: '/users', icon: Users, label: 'Users' },
];

const getPageTitle = (pathname) => {
  if (pathname === '/') return 'Dashboard';
  return pathname.slice(1).replace(/-/g, ' ').replace(/\b\w/g, (char) => char.toUpperCase());
};

export default function Layout() {
  const { logout, user } = useAuth();
  const location = useLocation();
  const [sidebarOpen, setSidebarOpen] = useState(false);

  return (
    <div className="app-container">
      <aside className={`sidebar ${sidebarOpen ? 'open' : ''}`}>
        <div className="sidebar-header">
          <div className="brand-mark">
            <Warehouse size={20} />
          </div>
          <div>
            <span>Warehouse Manager</span>
            <small>Operations Console</small>
          </div>
          <button className="sidebar-close" onClick={() => setSidebarOpen(false)} title="Close menu">
            <X size={18} />
          </button>
        </div>

        <nav className="sidebar-nav">
          {navItems.map((item) => (
            <NavLink
              key={item.path}
              to={item.path}
              end={item.path === '/'}
              className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
              onClick={() => setSidebarOpen(false)}
            >
              <item.icon size={17} />
              <span>{item.label}</span>
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-footer">
          <div>
            <span className="badge badge-success">ONLINE</span>
            <small>API proxy: localhost:8082</small>
          </div>
        </div>
      </aside>

      {sidebarOpen && <button className="sidebar-backdrop" onClick={() => setSidebarOpen(false)} title="Close menu" />}

      <main className="main-content">
        <header className="topbar">
          <div className="topbar-left">
            <button className="mobile-menu-btn" onClick={() => setSidebarOpen(true)} title="Open menu">
              <Menu size={20} />
            </button>
            <div>
              <p className="topbar-kicker">Warehouse Management System</p>
              <h2>{getPageTitle(location.pathname)}</h2>
            </div>
          </div>

          <div className="user-menu">
            <div className="user-avatar">{(user?.username || 'A').charAt(0).toUpperCase()}</div>
            <div className="user-meta">
              <span>{user?.username || 'Admin'}</span>
              <small>Operator</small>
            </div>
            <button className="btn btn-secondary" onClick={logout}>
              <LogOut size={14} /> Logout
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
