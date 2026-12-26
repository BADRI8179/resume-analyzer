import React, { useEffect, useMemo, useState } from 'react';
import api from '../api/axios';

const COLUMNS = [
  { id: 'SAVED', label: 'Saved', dot: 'bg-ink-300', hint: 'Jobs you want to apply to' },
  { id: 'APPLIED', label: 'Applied', dot: 'bg-brand-400', hint: 'Applications sent' },
  { id: 'INTERVIEW', label: 'Interview', dot: 'bg-grade-mid', hint: 'Interviews scheduled or done' },
  { id: 'OFFER', label: 'Offer', dot: 'bg-grade-strong', hint: 'Offers received' },
  { id: 'REJECTED', label: 'Rejected', dot: 'bg-grade-weak', hint: 'Not moving forward' },
];

const EMPTY = { company: '', jobTitle: '', status: 'SAVED', jobUrl: '', notes: '', analysisId: '', appliedDate: '' };

const inputCls = (bad) =>
  `w-full rounded-xl border px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400 ${bad ? 'border-grade-weak' : 'border-ink-100'}`;

function Field({ label, error, children }) {
  return (
    <div className="min-w-0">
      <label className="block text-xs font-medium text-ink-700 mb-1">{label}</label>
      {children}
      {error && <p className="text-xs text-grade-weak mt-1">{error}</p>}
    </div>
  );
}

export default function Tracker() {
  const [apps, setApps] = useState([]);
  const [analyses, setAnalyses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [pageError, setPageError] = useState('');
  const [editingId, setEditingId] = useState(null); // null = closed, 'new' = adding
  const [form, setForm] = useState(EMPTY);
  const [errors, setErrors] = useState({});
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    Promise.all([api.get('/applications'), api.get('/analyses')])
      .then(([a, h]) => {
        setApps(a.data);
        setAnalyses(h.data);
      })
      .catch(() => setPageError('Could not load your applications. Please refresh.'))
      .finally(() => setLoading(false));
  }, []);

  const byStatus = useMemo(() => {
    const map = Object.fromEntries(COLUMNS.map((c) => [c.id, []]));
    apps.forEach((a) => (map[a.status] || map.SAVED).push(a));
    return map;
  }, [apps]);

  const scanFor = (id) => analyses.find((a) => a.id === id);

  const openNew = () => {
    setForm(EMPTY);
    setErrors({});
    setEditingId('new');
  };
  const openEdit = (a) => {
    setForm({
      company: a.company, jobTitle: a.jobTitle, status: a.status, jobUrl: a.jobUrl || '', notes: a.notes || '',
      analysisId: a.analysisId ? String(a.analysisId) : '', appliedDate: a.appliedDate || '',
    });
    setErrors({});
    setEditingId(a.id);
  };

  const payload = (f) => ({
    company: f.company.trim(),
    jobTitle: f.jobTitle.trim(),
    status: f.status,
    jobUrl: f.jobUrl.trim() || null,
    notes: f.notes.trim() || null,
    analysisId: f.analysisId ? Number(f.analysisId) : null,
    appliedDate: f.appliedDate || null,
  });

  const save = async (e) => {
    e.preventDefault();
    const next = {};
    if (!form.company.trim()) next.company = 'Company is required';
    if (!form.jobTitle.trim()) next.jobTitle = 'Job title is required';
    if (form.jobUrl.trim() && !/^https?:\/\//i.test(form.jobUrl.trim())) next.jobUrl = 'Link must start with http:// or https://';
    setErrors(next);
    if (Object.keys(next).length) return;

    setSaving(true);
    setPageError('');
    try {
      if (editingId === 'new') {
        const { data } = await api.post('/applications', payload(form));
        setApps((list) => [data, ...list]);
      } else {
        const { data } = await api.put(`/applications/${editingId}`, payload(form));
        setApps((list) => list.map((x) => (x.id === data.id ? data : x)));
      }
      setEditingId(null);
    } catch (err) {
      setPageError(err.response?.data?.message || 'Could not save. Please try again.');
    } finally {
      setSaving(false);
    }
  };

  const move = async (a, status) => {
    if (status === a.status) return;
    const before = apps;
    const body = { ...payload({ ...EMPTY, ...a, analysisId: a.analysisId ? String(a.analysisId) : '', jobUrl: a.jobUrl || '', notes: a.notes || '', appliedDate: a.appliedDate || '' }), status };
    setApps((list) => list.map((x) => (x.id === a.id ? { ...x, status } : x)));
    try {
      const { data } = await api.put(`/applications/${a.id}`, body);
      setApps((list) => list.map((x) => (x.id === data.id ? data : x)));
    } catch {
      setApps(before);
      setPageError('Could not move that application. Please try again.');
    }
  };

  const remove = async (a) => {
    const before = apps;
    setApps((list) => list.filter((x) => x.id !== a.id));
    try {
      await api.delete(`/applications/${a.id}`);
    } catch {
      setApps(before);
      setPageError('Could not delete that application. Please try again.');
    }
  };

  const active = byStatus.APPLIED.length + byStatus.INTERVIEW.length;

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 pt-8 pb-16">
      <div className="flex flex-col sm:flex-row sm:items-end sm:justify-between gap-3 mb-6">
        <div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-ink-800">Job tracker</h1>
          <p className="text-sm text-ink-500 mt-1">Keep every application in one place and link each one to the resume scan you used.</p>
        </div>
        <button
          onClick={openNew}
          className="shrink-0 bg-gradient-to-r from-brand-500 to-brand-400 text-white text-sm font-semibold px-6 py-2.5 rounded-full shadow-md shadow-brand-100 hover:opacity-90 transition-opacity"
        >
          + Add application
        </button>
      </div>

      <div className="grid grid-cols-2 lg:grid-cols-4 gap-3 mb-6">
        {[
          ['Tracked', apps.length, 'jobs in total'],
          ['Active', active, 'applied or interviewing'],
          ['Interviews', byStatus.INTERVIEW.length, 'in progress'],
          ['Offers', byStatus.OFFER.length, 'received'],
        ].map(([label, value, hint]) => (
          <div key={label} className="soft-card px-4 py-3.5 min-w-0">
            <div className="text-[11px] font-semibold uppercase tracking-wide text-ink-400">{label}</div>
            <div className="text-2xl font-mono font-bold text-ink-800 mt-1 leading-none">{value}</div>
            <div className="text-[11px] text-ink-400 mt-1.5 truncate">{hint}</div>
          </div>
        ))}
      </div>

      {pageError && (
        <div className="mb-4 text-sm text-grade-weak bg-red-50 border border-red-100 rounded-xl px-3 py-2">{pageError}</div>
      )}

      {editingId !== null && (
        <form onSubmit={save} noValidate className="soft-card p-5 sm:p-6 mb-6">
          <h2 className="text-sm font-semibold text-ink-800 mb-4">{editingId === 'new' ? 'Add application' : 'Edit application'}</h2>
          <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-4">
            <Field label="Company" error={errors.company}>
              <input id="app-company" className={inputCls(errors.company)} value={form.company} onChange={(e) => setForm({ ...form, company: e.target.value })} placeholder="e.g. Acme Technologies" />
            </Field>
            <Field label="Job title" error={errors.jobTitle}>
              <input id="app-title" className={inputCls(errors.jobTitle)} value={form.jobTitle} onChange={(e) => setForm({ ...form, jobTitle: e.target.value })} placeholder="e.g. Java Developer" />
            </Field>
            <Field label="Status">
              <select id="app-status" className={inputCls(false)} value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
                {COLUMNS.map((c) => <option key={c.id} value={c.id}>{c.label}</option>)}
              </select>
            </Field>
            <Field label="Job link (optional)" error={errors.jobUrl}>
              <input id="app-url" className={inputCls(errors.jobUrl)} value={form.jobUrl} onChange={(e) => setForm({ ...form, jobUrl: e.target.value })} placeholder="https://…" />
            </Field>
            <Field label="Applied on (optional)">
              <input id="app-date" type="date" className={inputCls(false)} value={form.appliedDate} onChange={(e) => setForm({ ...form, appliedDate: e.target.value })} />
            </Field>
            <Field label="Resume scan used (optional)">
              <select id="app-scan" className={inputCls(false)} value={form.analysisId} onChange={(e) => setForm({ ...form, analysisId: e.target.value })}>
                <option value="">None</option>
                {analyses.map((a) => (
                  <option key={a.id} value={a.id}>{a.targetRole} - {a.overallScore}/100 ({new Date(a.createdAt).toLocaleDateString()})</option>
                ))}
              </select>
            </Field>
          </div>
          <div className="mt-4">
            <Field label="Notes (optional)">
              <textarea id="app-notes" rows={3} className={`${inputCls(false)} resize-y`} value={form.notes} onChange={(e) => setForm({ ...form, notes: e.target.value })} placeholder="Recruiter name, interview rounds, follow-up date…" />
            </Field>
          </div>
          <div className="mt-4 flex gap-3">
            <button type="submit" disabled={saving} className="bg-gradient-to-r from-brand-500 to-brand-400 disabled:opacity-60 text-white text-sm font-semibold px-6 py-2.5 rounded-full shadow-md shadow-brand-100 hover:opacity-90 transition-opacity">
              {saving ? 'Saving…' : 'Save'}
            </button>
            <button type="button" onClick={() => setEditingId(null)} className="text-sm font-medium text-ink-500 hover:text-ink-700 px-4 py-2.5">Cancel</button>
          </div>
        </form>
      )}

      {loading ? (
        <div className="soft-card p-10 text-center text-sm text-ink-400">Loading your applications…</div>
      ) : (
        <div className="grid sm:grid-cols-2 lg:grid-cols-5 gap-4 items-start">
          {COLUMNS.map((col) => (
            <section key={col.id} className="rounded-2xl bg-ink-50/70 p-3 min-w-0">
              <header className="flex items-center justify-between px-1.5 pt-1 pb-3">
                <div className="flex items-center gap-2 min-w-0">
                  <span className={`h-2.5 w-2.5 rounded-full shrink-0 ${col.dot}`} />
                  <h2 className="text-sm font-semibold text-ink-800 truncate">{col.label}</h2>
                </div>
                <span className="text-xs font-mono text-ink-400">{byStatus[col.id].length}</span>
              </header>
              <div className="space-y-2.5">
                {byStatus[col.id].length === 0 && (
                  <div className="rounded-xl border border-dashed border-ink-200 px-3 py-6 text-center text-xs text-ink-400">{col.hint}</div>
                )}
                {byStatus[col.id].map((a) => {
                  const scan = a.analysisId ? scanFor(a.analysisId) : null;
                  return (
                    <article key={a.id} className="soft-card p-3.5 min-w-0">
                      <h3 className="text-sm font-semibold text-ink-800 break-words">{a.jobTitle}</h3>
                      <p className="text-xs text-ink-500 mt-0.5 break-words">{a.company}</p>
                      <div className="flex flex-wrap gap-1.5 mt-2">
                        {a.appliedDate && <span className="text-[11px] font-mono text-ink-500 bg-ink-50 rounded-full px-2 py-0.5">{a.appliedDate}</span>}
                        {scan && <span className="text-[11px] font-semibold text-brand-600 bg-brand-50 rounded-full px-2 py-0.5">Scan {scan.overallScore}/100</span>}
                      </div>
                      {a.notes && <p className="text-xs text-ink-500 mt-2 line-clamp-3 break-words">{a.notes}</p>}
                      {a.jobUrl && (
                        <a href={a.jobUrl} target="_blank" rel="noreferrer" className="block text-xs font-semibold text-brand-500 hover:text-brand-600 mt-2 truncate">Open job post</a>
                      )}
                      <div className="mt-3 pt-3 border-t border-ink-100 space-y-2.5">
                        <select
                          aria-label={`Move ${a.jobTitle} to another stage`}
                          value={a.status}
                          onChange={(e) => move(a, e.target.value)}
                          className="w-full text-xs rounded-lg border border-ink-100 bg-white px-2 py-1.5 focus:outline-none focus:ring-2 focus:ring-brand-400"
                        >
                          {COLUMNS.map((c) => <option key={c.id} value={c.id}>{c.label}</option>)}
                        </select>
                        <div className="flex items-center justify-between">
                          <button onClick={() => openEdit(a)} className="text-xs font-semibold text-brand-500 hover:text-brand-600">Edit</button>
                          <button onClick={() => remove(a)} className="text-xs font-semibold text-grade-weak hover:opacity-80">Delete</button>
                        </div>
                      </div>
                    </article>
                  );
                })}
              </div>
            </section>
          ))}
        </div>
      )}
    </div>
  );
}
