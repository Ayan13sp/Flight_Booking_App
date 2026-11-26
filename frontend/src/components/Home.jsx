import { useCallback, useEffect, useState } from 'react';
import { api } from '../api';
import { useDealUpdates } from '../useDealUpdates';
import DealCard from './DealCard';
import './Home.css';

export default function Home() {
  const [deals, setDeals] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [now, setNow] = useState(Date.now());

  const loadDeals = useCallback(async () => {
    try {
      setDeals(await api.getActiveDeals());
      setError('');
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadDeals();
  }, [loadDeals]);

  useDealUpdates(loadDeals);

  // Re-render every 30s so countdowns stay current and expired deals disappear.
  useEffect(() => {
    const timer = setInterval(() => setNow(Date.now()), 30_000);
    return () => clearInterval(timer);
  }, []);

  const activeDeals = deals.filter((deal) => new Date(deal.expiresAt).getTime() > now);

  return (
    <div className="animate-fade-in">
      <h2>Special Deals</h2>
      <p className="muted page-intro">
        Limited-time fares, updated live. Book with your name and phone number, no account needed.
      </p>

      {error && <div className="alert alert-error">{error}</div>}

      {loading ? (
        <p className="muted">Loading deals…</p>
      ) : activeDeals.length === 0 ? (
        <div className="empty-state glass-panel">No active deals right now. Check back soon!</div>
      ) : (
        <div className="deals-grid">
          {activeDeals.map((deal) => (
            <DealCard key={deal.id} deal={deal} now={now} />
          ))}
        </div>
      )}
    </div>
  );
}
