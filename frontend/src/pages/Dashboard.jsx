import React, { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/axios';
import ResumeFileInput from '../components/ResumeFileInput.jsx';
import AnalysisView from '../components/AnalysisView.jsx';
import BulletRewriter from '../components/BulletRewriter.jsx';
import StatsStrip from '../components/StatsStrip.jsx';

const MAX_RESUME_LENGTH = 20000;
const MAX_JD_LENGTH = 10000;

const inputCls = (bad) =>
  `w-full rounded-xl border px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400 ${bad ? 'border-grade-weak' : 'border-ink-100'}`;

export default function Dashboard() {
  const [mode, setMode] = useState('paste'); // 'paste' | 'upload'
  const [form, setForm] = useState({ targetRole: '', resumeText: '', jobDescription: '' });
  const [showJd, setShowJd] = useState(false);
  const [file, setFile] = useState(null);
  const [errors, setErrors] = useState({});
  const [submitError, setSubmitError] = useState('');
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [history, setHistory] = useState([]);
  const [roleOptions, setRoleOptions] = useState([]);
  const resultsRef = useRef(null);

  // On phones the results sit below the form, so bring them into view.
  useEffect(() => {
    if ((loading || result) && window.innerWidth < 1024) {
      resultsRef.current?.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  }, [loading, result]);

  useEffect(() => {
    api.get('/analyses').then(({ data }) => setHistory(data)).catch(() => {});
    api.get('/roles').then(({ data }) => setRoleOptions(data)).catch(() => {});
  }, []);

  const switchMode = (next) => {
    setMode(next);
    setErrors({});
    setSubmitError('');
  };

  const validate = () => {
    const next = {};
    if (!form.targetRole.trim()) next.targetRole = 'Target role is required';
    if (mode === 'paste') {
      if (!form.resumeText.trim()) next.resumeText = 'Resume text is required';
      else if (form.resumeText.trim().length < 50) next.resumeText = 'Please paste more of your resume (min 50 characters)';
      else if (form.resumeText.length > MAX_RESUME_LENGTH) next.resumeText = `Resume text must be under ${MAX_RESUME_LENGTH} characters`;
    } else if (!file) {
      next.file = 'Please select a resume file';
    }
    if (form.jobDescription.length > MAX_JD_LENGTH) next.jobDescription = `Job description must be under ${MAX_JD_LENGTH} characters`;
    setErrors(next);
    return Object.keys(next).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitError('');
    if (!validate()) return;

    setLoading(true);
    setResult(null);
    try {
      let data;
      if (mode === 'paste') {
        ({ data } = await api.post('/analyses', { ...form, jobDescription: form.jobDescription.trim() || null }));
      } else {
        const formData = new FormData();
        formData.append('file', file);
        formData.append('targetRole', form.targetRole);
        if (form.jobDescription.trim()) formData.append('jobDescription', form.jobDescription);
        ({ data } = await api.post('/analyses/upload', formData, { headers: { 'Content-Type': undefined } }));
      }
      setResult(data);
      if (!data.fromCache) setHistory((h) => [data, ...h]);
    } catch (err) {
      setSubmitError(err.response?.data?.message || 'Analysis failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 pt-8 pb-16">
      <div className="mb-6 print:hidden">
        <h1 className="text-2xl sm:text-3xl font-extrabold text-ink-800">Analyze your resume</h1>
        <p className="text-sm text-ink-500 mt-1">Paste your resume or upload a PDF/DOCX, name the role, and get scored in seconds.</p>
      </div>

      <div className="grid lg:grid-cols-12 gap-6 items-start">
        {/* Left: input form + rewriter. Scrolls with the page so no part gets cut off. */}
        <div className="contents lg:block lg:col-span-5 lg:space-y-6 min-w-0 print:hidden">
        <form onSubmit={handleSubmit} noValidate className="soft-card p-5 sm:p-6 space-y-4 order-1 lg:order-none">
          <div>
            <label htmlFor="target-role" className="block text-sm font-medium text-ink-700 mb-1">Target role</label>
            <input
              id="target-role" type="text" value={form.targetRole}
              onChange={(e) => setForm({ ...form, targetRole: e.target.value })}
              placeholder="e.g. Backend Developer" className={inputCls(errors.targetRole)}
              list="role-options" autoComplete="off"
            />
            <datalist id="role-options">
              {roleOptions.map((r) => <option key={r} value={r} />)}
            </datalist>
            {errors.targetRole && <p className="text-xs text-grade-weak mt-1">{errors.targetRole}</p>}
          </div>

          <div>
            <div className="flex items-center justify-between mb-2">
              <label className="block text-sm font-medium text-ink-700">Resume</label>
              <div className="flex text-xs font-medium rounded-full bg-ink-50 p-1">
                {[['paste', 'Paste text'], ['upload', 'Upload file']].map(([id, label]) => (
                  <button
                    key={id} type="button" onClick={() => switchMode(id)}
                    className={`px-3 py-1.5 rounded-full transition-colors ${mode === id ? 'bg-white text-brand-600 shadow-sm' : 'text-ink-400'}`}
                  >
                    {label}
                  </button>
                ))}
              </div>
            </div>

            {mode === 'paste' ? (
              <>
                <textarea
                  id="resume-text" rows={12} value={form.resumeText}
                  onChange={(e) => setForm({ ...form, resumeText: e.target.value })}
                  placeholder="Paste the full text of your resume here…"
                  className={`${inputCls(errors.resumeText)} resize-y`}
                />
                <div className="flex justify-between mt-1">
                  <span className="text-xs text-grade-weak">{errors.resumeText}</span>
                  <span className="text-xs font-mono text-ink-400">{form.resumeText.length}/{MAX_RESUME_LENGTH}</span>
                </div>
              </>
            ) : (
              <ResumeFileInput file={file} onFileSelect={setFile} onRemove={() => setFile(null)} error={errors.file} />
            )}
          </div>

          <div>
            <button type="button" onClick={() => setShowJd((v) => !v)} className="text-sm font-medium text-brand-500 hover:text-brand-600">
              {showJd ? '− Remove job description' : '+ Match against a job description (optional)'}
            </button>
            {showJd && (
              <div className="mt-2">
                <textarea
                  id="job-description" rows={6} value={form.jobDescription}
                  onChange={(e) => setForm({ ...form, jobDescription: e.target.value })}
                  placeholder="Paste the job posting to see which required skills your resume is missing…"
                  className={`${inputCls(errors.jobDescription)} resize-y`}
                />
                <div className="flex justify-between mt-1">
                  <span className="text-xs text-grade-weak">{errors.jobDescription}</span>
                  <span className="text-xs font-mono text-ink-400">{form.jobDescription.length}/{MAX_JD_LENGTH}</span>
                </div>
              </div>
            )}
          </div>

          {submitError && (
            <div className="text-sm text-grade-weak bg-red-50 border border-red-100 rounded-xl px-3 py-2">{submitError}</div>
          )}

          <button
            type="submit" disabled={loading}
            className="w-full bg-gradient-to-r from-brand-500 to-brand-400 disabled:opacity-60 text-white text-sm font-semibold px-6 py-3 rounded-full shadow-md shadow-brand-100 hover:opacity-90 transition-opacity"
          >
            {loading ? 'Analyzing…' : 'Analyze resume'}
          </button>
        </form>

        <div className="order-3 lg:order-none min-w-0"><BulletRewriter role={form.targetRole} /></div>
        </div>

        {/* Right: results, or useful content while there are none */}
        <div ref={resultsRef} className="order-2 lg:order-none lg:col-span-7 space-y-6 min-w-0">
          {loading && (
            <div className="soft-card p-10 flex flex-col items-center justify-center gap-2">
              <div className="w-6 h-6 border-2 border-brand-200 border-t-brand-500 rounded-full animate-spin mb-1" />
              <p className="text-sm font-medium text-brand-600">
                {mode === 'upload' ? 'Extracting text and reviewing…' : 'Reading your resume…'}
              </p>
              <p className="text-xs text-ink-400 text-center">Scoring the role fit, ATS readiness and keyword coverage.</p>
            </div>
          )}

          {!loading && result && (
            <div className="soft-card p-5 sm:p-6">
              <div className="flex items-center gap-2 mb-5 min-w-0">
                <span className="text-xs font-semibold text-brand-600 bg-brand-50 rounded-full px-2.5 py-1 shrink-0">Result</span>
                <h2 className="text-lg font-bold text-ink-800 truncate flex-1">{result.targetRole}</h2>
                <button
                  type="button" onClick={() => window.print()}
                  className="print:hidden shrink-0 text-xs font-semibold text-brand-500 hover:text-brand-600 bg-brand-50 hover:bg-brand-100 rounded-full px-3 py-1.5 transition-colors"
                >
                  Download report
                </button>
              </div>
              {result.fromCache && (
                <div className="print:hidden mb-4 text-xs text-ink-600 bg-ink-50 border border-ink-100 rounded-xl px-3 py-2">
                  You've already scanned this exact resume and role, so this is your saved result. No AI request was used.
                </div>
              )}
              <AnalysisView analysis={result} printable />
            </div>
          )}

          {!loading && !result && (
            <>
              <StatsStrip analyses={history} />

              <div className="soft-card p-5 sm:p-6">
                <h2 className="text-sm font-semibold text-ink-800 mb-4">What you get from every scan</h2>
                <div className="grid sm:grid-cols-2 gap-3">
                  {[
                    ['AI score and feedback', 'Strengths, weaknesses and suggestions for the exact role you type.'],
                    ['ATS health check', 'Rule-based checks for contact details, sections, verbs and numbers.'],
                    ['Resume X-ray', 'Your own text with keywords, verbs and weak phrases highlighted.'],
                    ['Roadmap, interview prep, cover letter', 'A learning plan, likely questions and a letter drawn from your resume.'],
                  ].map(([t, d]) => (
                    <div key={t} className="rounded-xl bg-ink-50/60 p-3.5 min-w-0">
                      <div className="text-sm font-semibold text-ink-800">{t}</div>
                      <p className="text-xs text-ink-500 mt-1">{d}</p>
                    </div>
                  ))}
                </div>
              </div>
            </>
          )}

          {!loading && history.length > 0 && (
            <div className="soft-card p-5 print:hidden">
              <div className="flex items-center justify-between mb-3">
                <h2 className="text-sm font-semibold text-ink-800">Recent scans</h2>
                <Link to="/history" className="text-xs font-semibold text-brand-500 hover:text-brand-600">View all</Link>
              </div>
              <ul className="divide-y divide-ink-100">
                {history.slice(0, 3).map((a) => (
                  <li key={a.id} className="py-2.5 flex items-center justify-between gap-3">
                    <div className="min-w-0">
                      <div className="text-sm font-medium text-ink-800 truncate">{a.targetRole}</div>
                      <div className="text-xs font-mono text-ink-400">{new Date(a.createdAt).toLocaleDateString()}</div>
                    </div>
                    <span className="text-sm font-mono font-semibold text-ink-700 shrink-0">{a.overallScore}/100</span>
                  </li>
                ))}
              </ul>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
