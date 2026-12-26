import React, { useEffect, useState } from 'react';
import { Link, NavLink, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import Logo from './Logo.jsx';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [menuOpen, setMenuOpen] = useState(false);

  useEffect(() => {
    setMenuOpen(false);
  }, [location.pathname]);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const appLinks = [
    { to: '/', label: 'Home' },
    { to: '/dashboard', label: 'Analyze' },
    { to: '/tracker', label: 'Tracker' },
    { to: '/history', label: 'History' },
    ...(user?.role === 'ADMIN' ? [{ to: '/admin', label: 'Admin' }] : []),
  ];

  return (
    <div className="px-4 pt-4 print:hidden">
      <nav className="nav-float max-w-6xl mx-auto rounded-full px-5 py-2.5 flex items-center justify-between">
        <Link to="/" className="flex items-center gap-2 whitespace-nowrap">
          <Logo className="h-6 w-6" />
          <span className="font-semibold text-sm text-ink-800">Resume Scanner</span>
        </Link>

        {/* Desktop links */}
        <div className="hidden sm:flex items-center gap-1">
          {user ? (
            <>
              {appLinks.map((l) => (
                <NavLink
                  key={l.to}
                  to={l.to}
                  end
                  className={({ isActive }) => `text-sm font-medium px-3 py-1.5 rounded-full transition-colors ${isActive ? 'bg-brand-50 text-brand-600' : 'text-ink-500 hover:text-brand-600'}`}
                >
                  {l.label}
                </NavLink>
              ))}
              <button
                onClick={handleLogout}
                className="text-sm font-medium text-ink-500 hover:text-brand-600 px-3 py-1.5 rounded-full transition-colors ml-1"
              >
                Log out
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="text-sm font-medium text-ink-500 hover:text-brand-600 px-3 py-1.5 rounded-full transition-colors">
                Log in
              </Link>
              <Link to="/register" className="text-sm font-semibold bg-gradient-to-r from-brand-500 to-brand-400 text-white px-4 py-1.5 rounded-full hover:opacity-90 transition-opacity shadow-sm">
                Sign up free
              </Link>
            </>
          )}
        </div>

        {/* Mobile toggle */}
        <button
          className="sm:hidden p-2 -mr-2 text-ink-600"
          onClick={() => setMenuOpen((o) => !o)}
          aria-label="Toggle menu"
        >
          {menuOpen ? (
            <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
            </svg>
          ) : (
            <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6h16M4 12h16M4 18h16" />
            </svg>
          )}
        </button>
      </nav>

      {/* Mobile menu - a separate floating card below the pill */}
      {menuOpen && (
        <div className="sm:hidden nav-float max-w-6xl mx-auto rounded-2xl mt-2 p-3 flex flex-col gap-1">
          {user ? (
            <>
              {appLinks.map((l) => (
                <Link key={l.to} to={l.to} className="px-3 py-2 text-sm font-medium text-ink-600 hover:bg-brand-50 hover:text-brand-600 rounded-xl">
                  {l.label}
                </Link>
              ))}
              <button onClick={handleLogout} className="text-left px-3 py-2 text-sm font-medium text-ink-600 hover:bg-brand-50 hover:text-brand-600 rounded-xl">
                Log out
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="px-3 py-2 text-sm font-medium text-ink-600 hover:bg-brand-50 rounded-xl">
                Log in
              </Link>
              <Link to="/register" className="px-3 py-2 text-sm font-semibold text-brand-600 hover:bg-brand-50 rounded-xl">
                Sign up free
              </Link>
            </>
          )}
        </div>
      )}
    </div>
  );
}
