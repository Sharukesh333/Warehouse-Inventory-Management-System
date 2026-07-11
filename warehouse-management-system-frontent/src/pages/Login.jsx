import React, { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { Lock, User, Warehouse } from 'lucide-react';

export default function Login() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const { showToast } = useToast();

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError('');
    setLoading(true);

    const success = await login(username, password);
    setLoading(false);
    if (success) {
      showToast('Welcome back. Dashboard is ready.', 'success');
      return;
    }
    setError('Invalid username or password. Please check your credentials.');
    showToast('Authentication failed', 'danger');
  };

  return (
    <div className="auth-container">
      <section className="auth-intro">
        <div className="brand-mark large">
          <Warehouse size={30} />
        </div>
        <p className="eyebrow">Warehouse Management System</p>
        <h1>Run stock, orders, and suppliers from a focused dashboard.</h1>
        <p>
          Built for warehouse teams who need fast inventory visibility and simple daily controls.
        </p>
      </section>

      <div className="auth-card">
        <div className="auth-card-header">
          <h2>Sign in</h2>
          <p>Use your operator account to continue.</p>
        </div>

        {error && <div className="form-error">{error}</div>}

        <form onSubmit={handleSubmit}>
          <div className="input-group">
            <label className="input-label">Username</label>
            <div className="field-with-icon">
              <User size={16} />
              <input
                className="input-field"
                type="text"
                value={username}
                onChange={(event) => setUsername(event.target.value)}
                placeholder="admin"
                required
                disabled={loading}
                autoFocus
              />
            </div>
          </div>

          <div className="input-group">
            <label className="input-label">Password</label>
            <div className="field-with-icon">
              <Lock size={16} />
              <input
                className="input-field"
                type="password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                placeholder="Enter password"
                required
                disabled={loading}
              />
            </div>
          </div>

          <button className="btn btn-primary auth-submit" type="submit" disabled={loading}>
            {loading ? 'Signing in...' : 'Sign in'}
          </button>
        </form>
      </div>
    </div>
  );
}
