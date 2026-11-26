import { useCallback, useEffect, useState } from 'react';
import { adminAuth, api } from '../api';
import { useDealUpdates } from '../useDealUpdates';
import { formatDateTime, formatPrice, fromLocalInputValue, toLocalInputValue } from '../format';
import LoginForm from './LoginForm';
import './Admin.css';

const emptyForm = { departureCity: '', arrivalCity: '', cost: '', expiresAt: '' };

export default function Admin() {
  const [loggedIn, setLoggedIn] = useState(Boolean(adminAuth.get()));

  const logout = () => {
    adminAuth.clear();
    setLoggedIn(false);
  };

  return loggedIn ? <Dashboard onLogout={logout} /> : <LoginForm onLogin={() => setLoggedIn(true)} />;
}

function Dashboard({ onLogout }) {
  const [deals, setDeals] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const [message, setMessage] = useState(null); // { type, text }
  const [saving, setSaving] = useState(false);

  const handleError = useCallback(
    (err) => {
      if (err.status === 401) return onLogout(); // credentials no longer valid
      setMessage({ type: 'error', text: err.message });
    },
    [onLogout]
  );

  const loadData = useCallback(async () => {
    try {
      const [dealList, bookingList] = await Promise.all([api.admin.getDeals(), api.admin.getBookings()]);
      setDeals(dealList);
      setBookings(bookingList);
    } catch (err) {
      handleError(err);
    }
  }, [handleError]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  useDealUpdates(loadData);

  const resetForm = () => {
    setForm(emptyForm);
    setEditingId(null);
    setFieldErrors({});
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setFieldErrors({});
    setMessage(null);
    const payload = {
      departureCity: form.departureCity,
      arrivalCity: form.arrivalCity,
      cost: form.cost === '' ? null : Number(form.cost),
      expiresAt: form.expiresAt ? fromLocalInputValue(form.expiresAt) : null,
    };
    try {
      if (editingId) {
        await api.admin.updateDeal(editingId, payload);
        setMessage({ type: 'success', text: 'Deal updated.' });
      } else {
        await api.admin.createDeal(payload);
        setMessage({ type: 'success', text: 'Deal published.' });
      }
      resetForm();
      loadData();
    } catch (err) {
      setFieldErrors(err.fieldErrors);
      handleError(err);
    } finally {
      setSaving(false);
    }
  };

  const handleEdit = (deal) => {
    setForm({
      departureCity: deal.departureCity,
      arrivalCity: deal.arrivalCity,
      cost: String(deal.cost),
      expiresAt: toLocalInputValue(deal.expiresAt),
    });
    setEditingId(deal.id);
    setFieldErrors({});
    setMessage(null);
  };

  const handleDelete = async (deal) => {
    if (!window.confirm(`Delete the ${deal.departureCity} → ${deal.arrivalCity} deal?`)) return;
    setMessage(null);
    try {
      await api.admin.deleteDeal(deal.id);
      if (editingId === deal.id) resetForm();
      setMessage({ type: 'success', text: 'Deal deleted.' });
      loadData();
    } catch (err) {
      handleError(err);
    }
  };

  const field = (name, label, props = {}) => (
    <div className="form-group">
      <label htmlFor={name}>{label}</label>
      <input
        id={name}
        value={form[name]}
        onChange={(e) => setForm({ ...form, [name]: e.target.value })}
        className={fieldErrors[name] ? 'invalid' : ''}
        required
        {...props}
      />
      {fieldErrors[name] && <div className="field-error">{fieldErrors[name]}</div>}
    </div>
  );

  return (
    <div className="animate-fade-in">
      <div className="page-header">
        <h2>Admin Dashboard</h2>
        <button className="btn btn-secondary btn-small" onClick={onLogout}>Log out</button>
      </div>

      {message && <div className={`alert alert-${message.type}`}>{message.text}</div>}

      <div className="admin-container">
        <div className="form-panel glass-panel">
          <h3 className="form-title">{editingId ? 'Edit deal' : 'Create a deal'}</h3>
          <form onSubmit={handleSubmit} noValidate>
            {field('departureCity', 'Departure city', { placeholder: 'e.g. New York' })}
            {field('arrivalCity', 'Arrival city', { placeholder: 'e.g. London' })}
            {fieldErrors.differentCities && <div className="field-error">{fieldErrors.differentCities}</div>}
            {field('cost', 'Price (USD)', { type: 'number', min: '0.01', step: '0.01', placeholder: 'e.g. 299.99' })}
            {field('expiresAt', 'Expires at', { type: 'datetime-local' })}

            <button type="submit" className="btn btn-primary btn-block" disabled={saving}>
              {saving ? 'Saving…' : editingId ? 'Update deal' : 'Publish deal'}
            </button>
            {editingId && (
              <button type="button" className="btn btn-secondary btn-block" onClick={resetForm}>
                Cancel
              </button>
            )}
          </form>
        </div>

        <div className="list-panel glass-panel">
          <h3 className="form-title">All deals ({deals.length})</h3>
          <div className="deals-list">
            {deals.length === 0 ? (
              <p className="muted">No deals yet. Create one on the left.</p>
            ) : (
              deals.map((deal) => (
                <div key={deal.id} className={`list-item ${editingId === deal.id ? 'editing' : ''}`}>
                  <div className="item-info">
                    <h4>
                      {deal.departureCity} <span className="icon-plane">✈</span> {deal.arrivalCity}
                      <span className={`badge ${deal.expired ? 'badge-expired' : 'badge-active'}`}>
                        {deal.expired ? 'Expired' : 'Active'}
                      </span>
                    </h4>
                    <div className="item-meta">
                      <span className="price-inline">{formatPrice(deal.cost)}</span> · Expires{' '}
                      {formatDateTime(deal.expiresAt)}
                    </div>
                  </div>
                  <div className="item-actions">
                    <button className="btn btn-secondary btn-small" onClick={() => handleEdit(deal)}>Edit</button>
                    <button className="btn btn-danger btn-small" onClick={() => handleDelete(deal)}>Delete</button>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      </div>

      <div className="glass-panel bookings-panel">
        <div className="page-header">
          <h3 className="form-title">Bookings ({bookings.length})</h3>
          <button className="btn btn-secondary btn-small" onClick={loadData}>Refresh</button>
        </div>
        {bookings.length === 0 ? (
          <p className="muted">No bookings yet.</p>
        ) : (
          <div className="table-wrapper">
            <table className="bookings-table">
              <thead>
                <tr>
                  <th>Ref</th>
                  <th>Passenger</th>
                  <th>Phone</th>
                  <th>Route</th>
                  <th>Price</th>
                  <th>Booked at</th>
                </tr>
              </thead>
              <tbody>
                {bookings.map((b) => (
                  <tr key={b.id}>
                    <td>#{b.id}</td>
                    <td>{b.passengerName}</td>
                    <td>{b.phone}</td>
                    <td>{b.departureCity} → {b.arrivalCity}</td>
                    <td>{formatPrice(b.cost)}</td>
                    <td>{formatDateTime(b.bookedAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
