import { useEffect, useState } from 'react';
import Home from './components/Home';
import Admin from './components/Admin';
import './App.css';

const tabFromHash = () => (window.location.hash === '#admin' ? 'admin' : 'home');

export default function App() {
  const [tab, setTab] = useState(tabFromHash);

  useEffect(() => {
    const onHashChange = () => setTab(tabFromHash());
    window.addEventListener('hashchange', onHashChange);
    return () => window.removeEventListener('hashchange', onHashChange);
  }, []);

  return (
    <div className="app-container">
      <header className="app-header">
        <a href="#" className="logo">✈ Book My Flight</a>
        <nav className="nav-links">
          <a href="#" className={`nav-btn ${tab === 'home' ? 'active' : ''}`}>Deals</a>
          <a href="#admin" className={`nav-btn ${tab === 'admin' ? 'active' : ''}`}>Admin</a>
        </nav>
      </header>

      <main className="main-content">
        <div className="container">{tab === 'admin' ? <Admin /> : <Home />}</div>
      </main>

      <footer className="app-footer">Built with Spring Boot &amp; React</footer>
    </div>
  );
}
