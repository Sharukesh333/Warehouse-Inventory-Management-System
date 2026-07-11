import React, { useCallback, useEffect, useMemo, useState } from 'react';
import api from '../utils/api';
import { useToast } from '../context/ToastContext';
import {
  AlertCircle,
  CheckCircle2,
  Edit3,
  Loader2,
  Plus,
  RefreshCw,
  Search,
  Trash2,
  X,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const pageConfigs = {
  Products: {
    endpoint: '/products',
    noun: 'product',
    description: 'Manage SKUs, pricing, suppliers, and category assignments.',
    searchEndpoint: '/products/search',
    columns: [
      { key: 'name', label: 'Product' },
      { key: 'sku', label: 'SKU', type: 'code' },
      { key: 'price', label: 'Price', type: 'money' },
      { key: 'quantity', label: 'Qty' },
      { key: 'category.name', label: 'Category' },
      { key: 'supplier.name', label: 'Supplier' },
    ],
    fields: [
      { name: 'name', label: 'Product name', type: 'text', required: true, placeholder: 'Wireless scanner' },
      { name: 'sku', label: 'SKU code', type: 'text', required: true, placeholder: 'SCN-1001' },
      { name: 'price', label: 'Unit price', type: 'number', required: true, step: '0.01' },
      { name: 'quantity', label: 'Opening quantity', type: 'number', required: true },
      { name: 'categoryId', label: 'Category ID', type: 'number', required: true },
      { name: 'supplierId', label: 'Supplier ID', type: 'number', required: true },
      { name: 'description', label: 'Description', type: 'textarea' },
    ],
    defaults: { quantity: 0 },
  },
  Categories: {
    endpoint: '/categories',
    noun: 'category',
    description: 'Group products into clear catalog sections.',
    columns: [
      { key: 'name', label: 'Category' },
      { key: 'description', label: 'Description' },
    ],
    fields: [
      { name: 'name', label: 'Category name', type: 'text', required: true },
      { name: 'description', label: 'Description', type: 'textarea' },
    ],
  },
  Warehouses: {
    endpoint: '/warehouses',
    noun: 'warehouse',
    description: 'Track storage locations and operating capacity.',
    columns: [
      { key: 'name', label: 'Warehouse' },
      { key: 'location', label: 'Location' },
      { key: 'capacity', label: 'Capacity' },
    ],
    fields: [
      { name: 'name', label: 'Warehouse name', type: 'text', required: true },
      { name: 'location', label: 'Location', type: 'text', required: true },
      { name: 'capacity', label: 'Capacity', type: 'number', required: true },
    ],
  },
  Inventory: {
    endpoint: '/inventory',
    noun: 'inventory record',
    description: 'Monitor stock levels, reorder limits, and availability.',
    columns: [
      { key: 'productName', label: 'Product' },
      { key: 'productSku', label: 'SKU', type: 'code' },
      { key: 'warehouseName', label: 'Warehouse' },
      { key: 'quantityInStock', label: 'In stock' },
      { key: 'availableQuantity', label: 'Available' },
      { key: 'status', label: 'Status', type: 'status' },
    ],
    fields: [
      { name: 'productId', label: 'Product ID', type: 'number', required: true },
      { name: 'warehouseId', label: 'Warehouse ID', type: 'number', required: true },
      { name: 'quantityInStock', label: 'Quantity in stock', type: 'number', required: true },
      { name: 'reorderLevel', label: 'Reorder level', type: 'number', required: true },
      { name: 'reservedQuantity', label: 'Reserved quantity', type: 'number' },
    ],
    defaults: { reservedQuantity: 0 },
  },
  Suppliers: {
    endpoint: '/suppliers',
    noun: 'supplier',
    description: 'Maintain vendor contact details for purchasing.',
    columns: [
      { key: 'name', label: 'Supplier' },
      { key: 'email', label: 'Email' },
      { key: 'phone', label: 'Phone' },
      { key: 'address', label: 'Address' },
    ],
    fields: [
      { name: 'name', label: 'Supplier company', type: 'text', required: true },
      { name: 'email', label: 'Email', type: 'email', required: true },
      { name: 'phone', label: 'Phone', type: 'text' },
      { name: 'address', label: 'Address', type: 'textarea' },
    ],
  },
  Orders: {
    endpoint: '/orders',
    noun: 'order',
    description: 'Review fulfillment status and customer orders.',
    readOnlyCreate: true,
    columns: [
      { key: 'orderNumber', label: 'Order no.', type: 'code' },
      { key: 'customerUsername', label: 'Customer' },
      { key: 'status', label: 'Status', type: 'status' },
      { key: 'totalAmount', label: 'Total', type: 'money' },
      { key: 'createdAt', label: 'Created', type: 'date' },
    ],
    fields: [],
  },
  Users: {
    endpoint: '/users',
    noun: 'user',
    description: 'Control operator accounts and access status.',
    columns: [
      { key: 'username', label: 'Username' },
      { key: 'email', label: 'Email' },
      { key: 'role', label: 'Role', type: 'code' },
      { key: 'status', label: 'Status', type: 'status' },
    ],
    fields: [
      { name: 'username', label: 'Username', type: 'text', required: true },
      { name: 'email', label: 'Email', type: 'email', required: true },
      { name: 'password', label: 'Password', type: 'password' },
      { name: 'role', label: 'Role', type: 'select', options: ['ROLE_ADMIN', 'ROLE_USER'] },
      { name: 'status', label: 'Status', type: 'select', options: ['ACTIVE', 'INACTIVE'] },
    ],
    defaults: { role: 'ROLE_USER', status: 'ACTIVE' },
  },
};

const sampleData = {
  Products: [
    { id: 1, name: 'Barcode Scanner', sku: 'SCN-1001', price: 79.99, quantity: 42, category: { name: 'Electronics' }, supplier: { name: 'Apex Logistics' } },
    { id: 2, name: 'Packing Tape', sku: 'PKG-2044', price: 4.5, quantity: 320, category: { name: 'Packing' }, supplier: { name: 'SupplyPro' } },
  ],
  Categories: [
    { id: 1, name: 'Electronics', description: 'Scanning and warehouse devices' },
    { id: 2, name: 'Packing', description: 'Boxes, tape, labels, and fillers' },
  ],
  Warehouses: [
    { id: 1, name: 'Central Hub', location: 'Chennai', capacity: 10000 },
    { id: 2, name: 'North Storage', location: 'Bengaluru', capacity: 6500 },
  ],
  Inventory: [
    { id: 1, productName: 'Barcode Scanner', productSku: 'SCN-1001', warehouseName: 'Central Hub', quantityInStock: 42, availableQuantity: 38, status: 'IN_STOCK' },
    { id: 2, productName: 'Thermal Labels', productSku: 'LBL-1180', warehouseName: 'North Storage', quantityInStock: 8, availableQuantity: 8, status: 'RESERVED' },
  ],
  Suppliers: [
    { id: 1, name: 'Apex Logistics', email: 'sales@apex.example', phone: '+91 98765 43210', address: 'Chennai' },
    { id: 2, name: 'SupplyPro', email: 'orders@supplypro.example', phone: '+91 91234 56780', address: 'Bengaluru' },
  ],
  Orders: [
    { id: 1, orderNumber: 'ORD-4F8A91B2', customerUsername: 'admin', status: 'PROCESSING', totalAmount: 624.5, createdAt: new Date().toISOString() },
    { id: 2, orderNumber: 'ORD-7C02E12A', customerUsername: 'operator', status: 'COMPLETED', totalAmount: 148.0, createdAt: new Date().toISOString() },
  ],
  Users: [
    { id: 1, username: 'admin', email: 'admin@warehouse.local', role: 'ROLE_ADMIN', status: 'ACTIVE' },
    { id: 2, username: 'operator', email: 'operator@warehouse.local', role: 'ROLE_USER', status: 'ACTIVE' },
  ],
};

const getValue = (item, key) => key.split('.').reduce((value, part) => value?.[part], item);

const normalizeList = (data) => {
  if (Array.isArray(data)) return data;
  if (Array.isArray(data?.content)) return data.content;
  if (Array.isArray(data?.data)) return data.data;
  return [];
};

const formatValue = (value, column) => {
  if (value === null || value === undefined || value === '') return <span className="muted">Not set</span>;
  if (column.type === 'money') return `₹${Number(value).toLocaleString('en-IN', { maximumFractionDigits: 2 })}`;
  if (column.type === 'date') return new Date(value).toLocaleDateString();
  if (column.type === 'code') return <code className="badge badge-primary">{value}</code>;
  if (column.type === 'status') {
    const status = String(value);
    const tone = ['COMPLETED', 'ACTIVE', 'IN_STOCK'].includes(status) ? 'success' : status.includes('OUT') || status.includes('CANCEL') ? 'danger' : 'warning';
    return <span className={`badge badge-${tone}`}>{status.replaceAll('_', ' ')}</span>;
  }
  return String(value);
};

export default function GenericCrudPage({ title, endpoint }) {
  const config = useMemo(() => ({ ...pageConfigs[title], endpoint: endpoint || pageConfigs[title]?.endpoint }), [endpoint, title]);
  const { showToast } = useToast();
  const { user } = useAuth();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [searchTerm, setSearchTerm] = useState('');
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingItem, setEditingItem] = useState(null);
  const [formData, setFormData] = useState({});
  const [saving, setSaving] = useState(false);

  const fetchData = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await api.get(config.endpoint);
      setItems(normalizeList(res.data));
    } catch {
      setItems(sampleData[title] || []);
      setError('Backend is not reachable, showing sample data so you can preview the interface.');
    } finally {
      setLoading(false);
    }
  }, [config.endpoint, title]);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  const filteredItems = useMemo(() => {
    const query = searchTerm.trim().toLowerCase();
    if (!query) return items;
    return items.filter((item) => JSON.stringify(item).toLowerCase().includes(query));
  }, [items, searchTerm]);

  const metrics = useMemo(() => {
    const lowStock = items.filter((item) => ['RESERVED', 'OUT_OF_STOCK'].includes(item.status)).length;
    const active = items.filter((item) => ['ACTIVE', 'IN_STOCK', 'PROCESSING', 'COMPLETED'].includes(item.status)).length;
    return { total: items.length, active, lowStock };
  }, [items]);

  const buildInitialForm = (item = null) => {
    const initial = { ...(config.defaults || {}) };
    config.fields.forEach((field) => {
      if (item) {
        initial[field.name] = item[field.name] ?? '';
      } else if (initial[field.name] === undefined) {
        initial[field.name] = field.type === 'select' ? field.options[0] : '';
      }
    });
    return initial;
  };

  const openAdd = () => {
    setEditingItem(null);
    setFormData(buildInitialForm());
    setIsModalOpen(true);
  };

  const openEdit = (item) => {
    setEditingItem(item);
    setFormData(buildInitialForm(item));
    setIsModalOpen(true);
  };

  const handleDelete = async (id) => {
    if (!window.confirm(`Delete this ${config.noun}?`)) return;
    try {
      await api.delete(`${config.endpoint}/${id}`);
      showToast(`${config.noun} deleted successfully.`, 'success');
      fetchData();
    } catch {
      setItems((current) => current.filter((item) => item.id !== id));
      showToast('Removed from preview data. Start the backend to persist changes.', 'info');
    }
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setSaving(true);
    const payload = Object.fromEntries(
      Object.entries(formData).map(([key, value]) => {
        const field = config.fields.find((item) => item.name === key);
        if (field?.type === 'number' && value !== '') return [key, Number(value)];
        return [key, value];
      })
    );

    try {
      if (editingItem) {
        await api.put(`${config.endpoint}/${editingItem.id}`, payload);
        showToast(`${config.noun} updated successfully.`, 'success');
      } else {
        await api.post(config.endpoint, payload);
        showToast(`${config.noun} created successfully.`, 'success');
      }
      setIsModalOpen(false);
      fetchData();
    } catch {
      if (editingItem) {
        setItems((current) => current.map((item) => (item.id === editingItem.id ? { ...item, ...payload } : item)));
      } else {
        setItems((current) => [{ id: Date.now(), ...payload }, ...current]);
      }
      setIsModalOpen(false);
      showToast('Saved in preview mode. Connect backend for permanent data.', 'info');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="resource-page">
      <div className="workspace-header">
        <div>
          <p className="eyebrow">Warehouse Operations</p>
          <h1 className="workspace-title">{title}</h1>
          <p className="page-description">{config.description}</p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={fetchData} disabled={loading}>
            <RefreshCw size={16} /> Refresh
          </button>
          {!config.readOnlyCreate && (
            <button className="btn btn-primary" onClick={openAdd}>
              <Plus size={16} /> Add {config.noun}
            </button>
          )}
        </div>
      </div>

      <div className="summary-grid compact">
        <div className="summary-tile">
          <span>Total records</span>
          <strong>{metrics.total}</strong>
        </div>
        <div className="summary-tile">
          <span>Healthy / active</span>
          <strong>{metrics.active || '-'}</strong>
        </div>
        <div className="summary-tile">
          <span>Needs attention</span>
          <strong>{metrics.lowStock || '-'}</strong>
        </div>
      </div>

      {error && (
        <div className="notice">
          <AlertCircle size={16} />
          <span>{error}</span>
        </div>
      )}

      <div className="card data-panel">
        <div className="table-controls">
          <div className="search-wrapper">
            <Search className="search-icon" size={16} />
            <input
              type="text"
              className="input-field search-input"
              placeholder={`Search ${title.toLowerCase()}...`}
              value={searchTerm}
              onChange={(event) => setSearchTerm(event.target.value)}
            />
          </div>
          <span className="record-count">{filteredItems.length} shown</span>
        </div>

        <div className="table-container">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                {config.columns.map((column) => (
                  <th key={column.key}>{column.label}</th>
                ))}
                <th className="actions-col">Actions</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr>
                  <td colSpan={config.columns.length + 2}>
                    <div className="table-state"><Loader2 className="spin" size={18} /> Loading records...</div>
                  </td>
                </tr>
              ) : filteredItems.length === 0 ? (
                <tr>
                  <td colSpan={config.columns.length + 2}>
                    <div className="table-state">
                      <CheckCircle2 size={18} /> No records match your search.
                    </div>
                  </td>
                </tr>
              ) : (
                filteredItems.map((item) => (
                  <tr key={item.id}>
                    <td className="id-cell">#{item.id}</td>
                    {config.columns.map((column) => (
                      <td key={column.key}>{formatValue(getValue(item, column.key), column)}</td>
                    ))}
                    <td className="actions-col">
                      <div className="row-actions">
                        {(!config.readOnlyCreate && user?.role === 'ROLE_ADMIN') && (
                          <button className="btn-icon" onClick={() => openEdit(item)} title="Edit">
                            <Edit3 size={15} />
                          </button>
                        )}
                        {user?.role === 'ROLE_ADMIN' && (
                          <button className="btn-icon danger" onClick={() => handleDelete(item.id)} title="Delete">
                            <Trash2 size={15} />
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {isModalOpen && (
        <div className="modal-overlay">
          <div className="modal-content">
            <div className="modal-header">
              <span>{editingItem ? `Edit ${config.noun}` : `New ${config.noun}`}</span>
              <button className="btn-icon" onClick={() => setIsModalOpen(false)} title="Close">
                <X size={16} />
              </button>
            </div>
            <form onSubmit={handleSubmit}>
              <div className="modal-body form-grid">
                {config.fields.map((field) => (
                  <div key={field.name} className={field.type === 'textarea' ? 'input-group wide' : 'input-group'}>
                    <label className="input-label">{field.label}</label>
                    {field.type === 'textarea' ? (
                      <textarea
                        className="input-field"
                        value={formData[field.name] || ''}
                        onChange={(event) => setFormData((current) => ({ ...current, [field.name]: event.target.value }))}
                        placeholder={field.placeholder}
                        required={field.required}
                      />
                    ) : field.type === 'select' ? (
                      <select
                        className="input-field"
                        value={formData[field.name] || ''}
                        onChange={(event) => setFormData((current) => ({ ...current, [field.name]: event.target.value }))}
                        required={field.required}
                      >
                        {field.options.map((option) => (
                          <option key={option} value={option}>{option}</option>
                        ))}
                      </select>
                    ) : (
                      <input
                        className="input-field"
                        type={field.type}
                        value={formData[field.name] || ''}
                        onChange={(event) => setFormData((current) => ({ ...current, [field.name]: event.target.value }))}
                        placeholder={field.placeholder}
                        required={field.required}
                        step={field.step}
                      />
                    )}
                  </div>
                ))}
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setIsModalOpen(false)}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  {saving ? 'Saving...' : 'Save'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
