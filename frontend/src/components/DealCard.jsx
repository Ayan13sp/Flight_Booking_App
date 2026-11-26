import { useState } from 'react';
import { api } from '../api';
import { formatDateTime, formatPrice, timeLeft } from '../format';

const emptyForm = { passengerName: '', phone: '' };

export default function DealCard({ deal, now }) {
  const [form, setForm] = useState(emptyForm);
  const [fieldErrors, setFieldErrors] = useState({});
  const [result, setResult] = useState(null); // { type: 'success' | 'error', text }
  const [submitting, setSubmitting] = useState(false);

  const update = (field) => (e) => setForm({ ...form, [field]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setFieldErrors({});
    setResult(null);
    try {
      const booking = await api.createBooking({
        dealId: deal.id,
        passengerName: form.passengerName.trim(),
        phone: form.phone.replace(/[\s()-]/g, ''),
      });
      setResult({ type: 'success', text: `Booked! Your reference is #${booking.id}.` });
      setForm(emptyForm);
    } catch (err) {
      const hasFieldErrors = Object.keys(err.fieldErrors).length > 0;
      setFieldErrors(err.fieldErrors);
      setResult({ type: 'error', text: hasFieldErrors ? 'Please fix the highlighted fields.' : err.message });
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="deal-card glass-panel">
      <div className="route">
        {deal.departureCity}
        <span className="icon-plane">✈</span>
        {deal.arrivalCity}
      </div>
      <div className="price">{formatPrice(deal.cost)}</div>
      <div className="expiry">
        <span className="badge badge-active">{timeLeft(deal.expiresAt, now)}</span>
        <span>{formatDateTime(deal.expiresAt)}</span>
      </div>

      <form className="booking-form" onSubmit={handleSubmit} noValidate>
        <input
          placeholder="Passenger name"
          aria-label="Passenger name"
          value={form.passengerName}
          onChange={update('passengerName')}
          className={fieldErrors.passengerName ? 'invalid' : ''}
          required
        />
        {fieldErrors.passengerName && <div className="field-error">Name {fieldErrors.passengerName}</div>}

        <input
          type="tel"
          placeholder="Phone, e.g. +14155550123"
          aria-label="Phone number"
          value={form.phone}
          onChange={update('phone')}
          className={fieldErrors.phone ? 'invalid' : ''}
          required
        />
        {fieldErrors.phone && <div className="field-error">Phone {fieldErrors.phone}</div>}

        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Booking…' : 'Book now'}
        </button>
        {result && <div className={`alert alert-${result.type}`}>{result.text}</div>}
      </form>
    </div>
  );
}
