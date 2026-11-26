import { useState } from 'react';
import { adminAuth, api } from '../api';

export default function LoginForm({ onLogin }) {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError('');
    adminAuth.set(username, password);
    try {
      await api.admin.getDeals(); // verifies the credentials
      onLogin();
    } catch (err) {
      adminAuth.clear();
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="login-panel glass-panel animate-fade-in">
      <h2>Admin login</h2>
      <p className="muted">Manage deals and view bookings.</p>
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label htmlFor="username">Username</label>
          <input id="username" autoComplete="username" value={username}
                 onChange={(e) => setUsername(e.target.value)} required />
        </div>
        <div className="form-group">
          <label htmlFor="password">Password</label>
          <input id="password" type="password" autoComplete="current-password" value={password}
                 onChange={(e) => setPassword(e.target.value)} required />
        </div>
        {error && <div className="alert alert-error">{error}</div>}
        <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
          {submitting ? 'Signing in…' : 'Sign in'}
        </button>
      </form>
    </div>
  );
}
