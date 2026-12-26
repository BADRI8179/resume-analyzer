import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ email: '', password: '' });
  const [errors, setErrors] = useState({});
  const [submitError, setSubmitError] = useState('');
  const [loading, setLoading] = useState(false);

  const validate = () => {
    const next = {};
    if (!form.email.trim()) next.email = 'Email is required';
    else if (!/^\S+@\S+\.\S+$/.test(form.email)) next.email = 'Enter a valid email';
    if (!form.password) next.password = 'Password is required';
    setErrors(next);
    return Object.keys(next).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitError('');
    if (!validate()) return;

    setLoading(true);
    const result = await login(form);
    setLoading(false);

    if (result.success) {
      navigate('/dashboard');
    } else {
      setSubmitError(result.message);
    }
  };

  return (
    <div className="min-h-[calc(100vh-90px)] grid grid-cols-1 lg:grid-cols-2 max-w-6xl mx-auto lg:gap-8 px-4 sm:px-6">
      {/* Brand panel - vivid gradient card */}
      <div className="hidden lg:flex bg-brand-gradient rounded-3xl flex-col justify-between p-12 my-4">
        <p className="text-white font-semibold">Resume Scanner</p>
        <div className="border-l-4 border-white/40 pl-4">
          <p className="text-2xl font-semibold text-white leading-snug max-w-sm">
            "Two scores instead of one opaque number - I finally knew what to fix before I applied."
          </p>
          <p className="mt-4 text-sm text-white/70">Feedback from an early user, paraphrased.</p>
        </div>
        <p className="text-xs text-white/60">© {new Date().getFullYear()} Resume Scanner</p>
      </div>

      {/* Form panel */}
      <div className="flex items-center justify-center py-12">
        <div className="w-full max-w-sm">
          <h1 className="text-2xl font-extrabold text-ink-800 mb-1">Welcome back</h1>
          <p className="text-sm text-ink-500 mb-6">Log in to run your next scan.</p>

          {submitError && (
            <div className="mb-4 text-sm text-grade-weak bg-red-50 border border-red-100 rounded-xl px-3 py-2">
              {submitError}
            </div>
          )}

          <form onSubmit={handleSubmit} noValidate className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-ink-700 mb-1">Email</label>
              <input
                type="email"
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
                className={`w-full rounded-xl border px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400 ${
                  errors.email ? 'border-grade-weak' : 'border-ink-100'
                }`}
                placeholder="you@example.com"
              />
              {errors.email && <p className="text-xs text-grade-weak mt-1">{errors.email}</p>}
            </div>

            <div>
              <label className="block text-sm font-medium text-ink-700 mb-1">Password</label>
              <input
                type="password"
                value={form.password}
                onChange={(e) => setForm({ ...form, password: e.target.value })}
                className={`w-full rounded-xl border px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400 ${
                  errors.password ? 'border-grade-weak' : 'border-ink-100'
                }`}
                placeholder="••••••••"
              />
              {errors.password && <p className="text-xs text-grade-weak mt-1">{errors.password}</p>}
            </div>

            <button
              type="submit"
              disabled={loading}
              className="w-full bg-gradient-to-r from-brand-500 to-brand-400 disabled:opacity-60 text-white text-sm font-semibold py-2.5 rounded-full shadow-md shadow-brand-100 hover:opacity-90 transition-opacity"
            >
              {loading ? 'Logging in…' : 'Log in'}
            </button>
          </form>

          <p className="text-sm text-ink-500 mt-6 text-center">
            Don't have an account?{' '}
            <Link to="/register" className="text-brand-600 font-semibold">
              Sign up
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
