import React, { useCallback, useEffect, useMemo, useState } from 'react';
import api from '../api/axios';

function Stat({ label, value, hint }) {
  return (
    <div className="soft-card px-4 py-3.5 min-w-0">
      <div className="text-[11px] font-semibold uppercase tracking-wide text-ink-400">{label}</div>
      <div className="text-2xl font-mono font-bold text-ink-800 mt-1 leading-none">{value}</div>
      <div className="text-[11px] text-ink-400 mt-1.5 truncate">{hint}</div>
    </div>
  );
}

function BarList({ items, empty }) {
  if (!items || items.length === 0) return <p className="text-sm text-ink-400">{empty}</p>;
  const max = Math.max(...items.map((i) => i.count), 1);
  return (
    <ul className="space-y-3">
      {items.map((i) => (
        <li key={i.name}>
          <div className="flex justify-between text-sm mb-1 gap-3">
            <span className="text-ink-700 truncate">{i.name}</span>
            <span className="font-mono text-ink-500 shrink-0">{i.count}</span>
          </div>
          <div className="h-2 rounded-full bg-ink-50 overflow-hidden">
            <div className="h-full rounded-full bg-gradient-to-r from-brand-500 to-pink-500" style={{ width: `${(i.count / max) * 100}%` }} />
          </div>
        </li>
      ))}
    </ul>
  );
}

/** Admin-only: usage stats and keyword-bank management. The server enforces the ADMIN role too. */
export default function Admin() {
  const [stats, setStats] = useState(null);
  const [roles, setRoles] = useState([]);
  const [selected, setSelected] = useState('');
  const [keywords, setKeywords] = useState([]);
  const [filter, setFilter] = useState('');
  const [newRole, setNewRole] = useState('');
  const [newKeyword, setNewKeyword] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const loadRoles = useCallback(async () => {
    const { data } = await api.get('/admin/roles');
    setRoles(data);
    return data;
  }, []);

  useEffect(() => {
    Promise.all([api.get('/admin/stats'), loadRoles()])
      .then(([s, r]) => {
        setStats(s.data);
        if (r.length) setSelected(r[0].role);
      })
      .catch((err) => setError(err.response?.status === 403 ? 'Admin access required.' : 'Could not load admin data.'));
  }, [loadRoles]);

  useEffect(() => {
    if (!selected) return;
    api.get('/admin/keywords', { params: { role: selected } })
      .then(({ data }) => setKeywords(data))
      .catch(() => setError('Could not load keywords.'));
    setNewRole(selected);
  }, [selected]);

  const visibleRoles = useMemo(
    () => roles.filter((r) => r.role.toLowerCase().includes(filter.trim().toLowerCase())),
    [roles, filter]
  );

  const addKeyword = async (e) => {
    e.preventDefault();
    setError('');
    if (!newRole.trim() || !newKeyword.trim()) {
      setError('Enter both a role and a keyword.');
      return;
    }
    setBusy(true);
    try {
      await api.post('/admin/keywords', { role: newRole.trim(), keyword: newKeyword.trim() });
      setNewKeyword('');
      const updated = await loadRoles();
      const match = updated.find((r) => r.role.toLowerCase() === newRole.trim().toLowerCase());
      const target = match ? match.role : selected;
      if (target === selected) {
        const { data } = await api.get('/admin/keywords', { params: { role: target } });
        setKeywords(data);
      } else {
        setSelected(target);
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Could not add that keyword.');
    } finally {
      setBusy(false);
    }
  };

  const removeKeyword = async (k) => {
    setError('');
    try {
      await api.delete(`/admin/keywords/${k.id}`);
      setKeywords((list) => list.filter((x) => x.id !== k.id));
      loadRoles();
    } catch {
      setError('Could not delete that keyword.');
    }
  };

  if (error && !stats) {
    return (
      <div className="max-w-6xl mx-auto px-4 sm:px-6 pt-8 pb-16">
        <div className="soft-card p-8 text-center text-sm text-grade-weak">{error}</div>
      </div>
    );
  }

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 pt-8 pb-16">
      <div className="mb-6">
        <h1 className="text-2xl sm:text-3xl font-extrabold text-ink-800">Admin</h1>
        <p className="text-sm text-ink-500 mt-1">Usage at a glance, and the keyword banks that drive keyword scoring.</p>
      </div>

      <div className="grid grid-cols-2 lg:grid-cols-4 gap-3 mb-6">
        <Stat label="Users" value={stats ? stats.totalUsers : '-'} hint="registered accounts" />
        <Stat label="Scans" value={stats ? stats.totalAnalyses : '-'} hint="all time" />
        <Stat label="Average score" value={stats ? stats.averageScore : '-'} hint="AI score out of 100" />
        <Stat label="Last 7 days" value={stats ? stats.analysesLast7Days : '-'} hint="new scans" />
      </div>

      <div className="grid lg:grid-cols-2 gap-6 mb-6">
        <div className="soft-card p-5 sm:p-6">
          <h2 className="text-sm font-semibold text-ink-800 mb-4">Most scanned roles</h2>
          <BarList items={stats?.topRoles} empty="No scans yet." />
        </div>
        <div className="soft-card p-5 sm:p-6">
          <h2 className="text-sm font-semibold text-ink-800 mb-1">Most common missing keywords</h2>
          <p className="text-xs text-ink-400 mb-4">Across the 300 most recent scans.</p>
          <BarList items={stats?.topMissingKeywords} empty="No data yet." />
        </div>
      </div>

      <div className="soft-card p-5 sm:p-6">
        <h2 className="text-sm font-semibold text-ink-800 mb-4">Keyword banks</h2>
        {error && <div className="mb-4 text-sm text-grade-weak bg-red-50 border border-red-100 rounded-xl px-3 py-2">{error}</div>}
        <div className="grid lg:grid-cols-12 gap-6">
          <div className="lg:col-span-4 min-w-0">
            <input
              id="role-filter" value={filter} onChange={(e) => setFilter(e.target.value)} placeholder="Filter roles…"
              className="w-full rounded-xl border border-ink-100 px-3 py-2 text-sm mb-3 focus:outline-none focus:ring-2 focus:ring-brand-400"
            />
            <ul className="max-h-80 overflow-y-auto space-y-1 pr-1">
              {visibleRoles.map((r) => (
                <li key={r.role}>
                  <button
                    onClick={() => setSelected(r.role)}
                    className={`w-full flex items-center justify-between gap-2 rounded-xl px-3 py-2 text-sm text-left transition-colors ${
                      selected === r.role ? 'bg-brand-50 text-brand-700 font-semibold' : 'text-ink-600 hover:bg-ink-50'
                    }`}
                  >
                    <span className="truncate">{r.role}</span>
                    <span className="text-xs font-mono text-ink-400 shrink-0">{r.keywordCount}</span>
                  </button>
                </li>
              ))}
              {visibleRoles.length === 0 && <li className="text-sm text-ink-400 px-3 py-2">No matching roles.</li>}
            </ul>
          </div>

          <div className="lg:col-span-8 min-w-0">
            <h3 className="text-sm font-semibold text-ink-700 mb-3 truncate">{selected || 'Select a role'}</h3>
            <div className="flex flex-wrap gap-2 mb-5 min-h-[2.5rem]">
              {keywords.map((k) => (
                <span key={k.id} className="inline-flex items-center gap-1.5 text-xs bg-ink-50 text-ink-700 border border-ink-100 rounded-full pl-3 pr-1.5 py-1">
                  {k.keyword}
                  <button onClick={() => removeKeyword(k)} aria-label={`Delete ${k.keyword}`} className="h-5 w-5 rounded-full text-ink-400 hover:bg-red-50 hover:text-grade-weak leading-none">×</button>
                </span>
              ))}
              {keywords.length === 0 && <span className="text-sm text-ink-400">No keywords for this role yet.</span>}
            </div>

            <form onSubmit={addKeyword} className="grid sm:grid-cols-[1fr_1fr_auto] gap-2 items-end">
              <div className="min-w-0">
                <label htmlFor="kw-role" className="block text-xs font-medium text-ink-700 mb-1">Role (new or existing)</label>
                <input id="kw-role" list="kw-roles" value={newRole} onChange={(e) => setNewRole(e.target.value)} className="w-full rounded-xl border border-ink-100 px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400" />
                <datalist id="kw-roles">{roles.map((r) => <option key={r.role} value={r.role} />)}</datalist>
              </div>
              <div className="min-w-0">
                <label htmlFor="kw-word" className="block text-xs font-medium text-ink-700 mb-1">Keyword</label>
                <input id="kw-word" value={newKeyword} onChange={(e) => setNewKeyword(e.target.value)} placeholder="e.g. kubernetes" className="w-full rounded-xl border border-ink-100 px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400" />
              </div>
              <button type="submit" disabled={busy} className="bg-gradient-to-r from-brand-500 to-brand-400 disabled:opacity-60 text-white text-sm font-semibold px-5 py-2.5 rounded-full shadow-md shadow-brand-100 hover:opacity-90 transition-opacity">
                {busy ? 'Adding…' : 'Add'}
              </button>
            </form>
          </div>
        </div>
      </div>
    </div>
  );
}
