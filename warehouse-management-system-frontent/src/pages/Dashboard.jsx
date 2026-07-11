import React, { useEffect, useMemo, useState } from 'react';
import api from '../utils/api';
import {
  Activity,
  AlertTriangle,
  ArrowUpRight,
  Boxes,
  ClipboardList,
  Package,
  RefreshCw,
  Truck,
  Warehouse,
} from 'lucide-react';

const fallbackStats = {
  totalProducts: 148,
  totalWarehouses: 6,
  totalSuppliers: 24,
  totalOrders: 84,
  lowStockItems: 7,
};

const fallbackActivity = [
  { title: 'Inventory adjusted', detail: 'Barcode Scanner stock updated in Central Hub', tag: 'STOCK' },
  { title: 'Order processing', detail: 'ORD-4F8A91B2 moved to processing', tag: 'ORDER' },
  { title: 'Supplier added', detail: 'SupplyPro was added as a vendor', tag: 'VENDOR' },
  { title: 'Low stock alert', detail: 'Thermal Labels reached reorder level', tag: 'ALERT' },
];

export default function Dashboard() {
  const [stats, setStats] = useState(fallbackStats);
  const [activity, setActivity] = useState(fallbackActivity);
  const [loading, setLoading] = useState(false);
  const [offline, setOffline] = useState(false);

  const fetchDashboard = async () => {
    setLoading(true);
    setOffline(false);
    try {
      const res = await api.get('/v1/dashboard/summary');
      const data = res.data || {};
      setStats({
        totalProducts: data.totalProducts ?? fallbackStats.totalProducts,
        totalWarehouses: data.totalWarehouses ?? fallbackStats.totalWarehouses,
        totalSuppliers: data.totalSuppliers ?? fallbackStats.totalSuppliers,
        totalOrders: data.totalOrders ?? fallbackStats.totalOrders,
        lowStockItems: data.lowStockProducts ?? fallbackStats.lowStockItems,
      });
      if (Array.isArray(data.recentActivities)) setActivity(data.recentActivities);
    } catch {
      setOffline(true);
      setStats(fallbackStats);
      setActivity(fallbackActivity);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDashboard();
  }, []);

  const statCards = useMemo(() => [
    { title: 'Products', value: stats.totalProducts, icon: Package, note: 'Active SKUs', tone: 'blue' },
    { title: 'Warehouses', value: stats.totalWarehouses, icon: Warehouse, note: 'Storage locations', tone: 'green' },
    { title: 'Suppliers', value: stats.totalSuppliers, icon: Truck, note: 'Vendor partners', tone: 'orange' },
    { title: 'Orders', value: stats.totalOrders, icon: ClipboardList, note: 'Fulfillment records', tone: 'blue' },
  ], [stats]);

  return (
    <div className="dashboard-page">
      <div className="dashboard-hero">
        <div>
          <p className="eyebrow">Live Warehouse Overview</p>
          <h1>Control your inventory from one clean workspace.</h1>
          <p>
            Track stock, orders, warehouses, and suppliers with fast actions designed for daily operations.
          </p>
        </div>
        <button className="btn btn-secondary" onClick={fetchDashboard} disabled={loading}>
          <RefreshCw className={loading ? 'spin' : ''} size={16} /> Refresh
        </button>
      </div>

      {offline && (
        <div className="notice">
          <AlertTriangle size={16} />
          <span>Backend is not reachable, so the dashboard is showing preview data.</span>
        </div>
      )}

      <div className="dashboard-grid">
        {statCards.map((stat) => (
          <div key={stat.title} className="stat-card">
            <div className={`stat-icon ${stat.tone}`}>
              <stat.icon size={20} />
            </div>
            <span>{stat.title}</span>
            <strong>{stat.value}</strong>
            <small>{stat.note}</small>
          </div>
        ))}
      </div>

      <div className="dashboard-columns">
        <section className="card operations-card">
          <div className="card-title">
            <span>Operational Health</span>
            <span className={stats.lowStockItems > 0 ? 'badge badge-warning' : 'badge badge-success'}>
              {stats.lowStockItems} low stock
            </span>
          </div>
          <div className="health-row">
            <div>
              <Boxes size={22} />
              <strong>{Math.max(stats.totalProducts - stats.lowStockItems, 0)}</strong>
              <span>Items with safe stock</span>
            </div>
            <div>
              <AlertTriangle size={22} />
              <strong>{stats.lowStockItems}</strong>
              <span>Need reorder checks</span>
            </div>
          </div>
          <div className="progress-track">
            <span style={{ width: `${Math.min(100, ((stats.totalProducts - stats.lowStockItems) / Math.max(stats.totalProducts, 1)) * 100)}%` }} />
          </div>
        </section>

        <section className="card">
          <div className="card-title">
            <span>Recent Activity</span>
            <Activity size={16} color="var(--primary)" />
          </div>
          <div className="activity-list">
            {activity.map((item, index) => (
              <div key={`${item.title}-${index}`} className="activity-item">
                <span className="activity-dot" />
                <div>
                  <strong>{item.title}</strong>
                  <p>{item.detail}</p>
                </div>
                <span className="badge badge-primary">{item.tag}</span>
              </div>
            ))}
          </div>
        </section>
      </div>

      <section className="quick-actions">
        <a href="/products">
          <Package size={18} />
          <span>Manage products</span>
          <ArrowUpRight size={16} />
        </a>
        <a href="/inventory">
          <Boxes size={18} />
          <span>Check inventory</span>
          <ArrowUpRight size={16} />
        </a>
        <a href="/orders">
          <ClipboardList size={18} />
          <span>Review orders</span>
          <ArrowUpRight size={16} />
        </a>
      </section>
    </div>
  );
}
