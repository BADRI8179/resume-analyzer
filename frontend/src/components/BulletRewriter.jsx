import React, { useState } from 'react';
import api from '../api/axios';
import CopyButton from './CopyButton.jsx';

/** Paste one weak bullet, get three stronger versions. Placeholders like [X%] mark numbers to fill in. */
export default function BulletRewriter({ role }) {
  const [bullet, setBullet] = useState('');
  const [rewrites, setRewrites] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const run = async (e) => {
    e.preventDefault();
    if (bullet.trim().length < 5) {
      setError('Paste a bullet point of at least 5 characters.');
      return;
    }
    setLoading(true);
    setError('');
    try {
      const { data } = await api.post('/analyses/rewrite-bullet', { bullet: bullet.trim(), targetRole: role || 'Software Developer' });
      setRewrites(data.rewrites);
    } catch (err) {
      setError(err.response?.data?.message || 'Could not rewrite that bullet. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="soft-card p-4 sm:p-5">
      <h2 className="text-sm font-semibold text-ink-800">Bullet rewriter</h2>
      <p className="text-xs text-ink-400 mt-0.5 mb-3">Paste one weak line from your resume and get three stronger versions.</p>
      <form onSubmit={run} className="flex flex-col sm:flex-row gap-2">
        <input
          id="bullet-input" type="text" value={bullet} onChange={(e) => setBullet(e.target.value)}
          placeholder="e.g. Worked on the login page of a library app"
          className="flex-1 min-w-0 rounded-xl border border-ink-100 px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400"
        />
        <button
          type="submit" disabled={loading}
          className="shrink-0 bg-gradient-to-r from-brand-500 to-brand-400 disabled:opacity-60 text-white text-sm font-semibold px-5 py-2.5 rounded-full shadow-md shadow-brand-100 hover:opacity-90 transition-opacity"
        >
          {loading ? 'Rewriting…' : 'Rewrite'}
        </button>
      </form>
      {error && <p className="text-xs text-grade-weak mt-2">{error}</p>}
      {rewrites.length > 0 && (
        <ul className="mt-3 space-y-2">
          {rewrites.map((r, i) => (
            <li key={i} className="flex items-start justify-between gap-3 rounded-xl bg-ink-50/60 p-3">
              <p className="text-sm text-ink-700 min-w-0 break-words">{r}</p>
              <CopyButton text={r} />
            </li>
          ))}
          <li className="text-[11px] text-ink-400 list-none">Replace anything in [brackets] with your real numbers.</li>
        </ul>
      )}
    </div>
  );
}
