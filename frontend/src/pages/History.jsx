import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/axios';
import AnalysisView from '../components/AnalysisView.jsx';
import StatsStrip from '../components/StatsStrip.jsx';
import ScoreTrend from '../components/ScoreTrend.jsx';
import CompareCard from '../components/CompareCard.jsx';

function scoreColorClass(score) {
  if (score >= 80) return 'text-grade-strong';
  if (score >= 60) return 'text-grade-mid';
  return 'text-grade-weak';
}

export default function History() {
  const [analyses, setAnalyses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [expandedId, setExpandedId] = useState(null);
  const [selected, setSelected] = useState([]); // up to two analysis ids to compare

  const toggleSelect = (id) =>
    setSelected((prev) => (prev.includes(id) ? prev.filter((x) => x !== id) : [...prev.slice(-1), id]));

  const picked = selected.map((id) => analyses.find((a) => a.id === id)).filter(Boolean)
    .sort((x, y) => new Date(x.createdAt) - new Date(y.createdAt));

  useEffect(() => {
    const fetchHistory = async () => {
      try {
        const { data } = await api.get('/analyses');
        setAnalyses(data);
      } catch (err) {
        setError(err.response?.data?.message || 'Could not load history.');
      } finally {
        setLoading(false);
      }
    };
    fetchHistory();
  }, []);

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 pt-8 pb-16">
      <div className="mb-6">
        <h1 className="text-2xl sm:text-3xl font-extrabold text-ink-800">Your scan history</h1>
        <p className="text-sm text-ink-500 mt-1">Every resume you've run through the scanner, saved here.</p>
      </div>

      {loading && (
        <div className="soft-card p-8 text-center text-sm text-ink-500">
          Loading history…
        </div>
      )}

      {error && (
        <div className="text-sm text-grade-weak bg-red-50 border border-red-100 rounded-xl px-3 py-2 mb-4">
          {error}
        </div>
      )}

      {!loading && !error && analyses.length === 0 && (
        <div className="soft-card p-10 text-center">
          <p className="text-sm text-ink-600 mb-4">
            No scans yet. Run your resume through the scanner to start building your history.
          </p>
          <Link to="/dashboard" className="inline-block bg-gradient-to-r from-brand-500 to-brand-400 text-white text-sm font-semibold px-5 py-2.5 rounded-full shadow-md shadow-brand-100 hover:opacity-90 transition-opacity">
            Analyze a resume
          </Link>
        </div>
      )}

      <div className="mb-5"><StatsStrip analyses={analyses} /></div>

      {analyses.length >= 2 && (
        <div className="grid lg:grid-cols-12 gap-5 mb-5 items-stretch">
          <div className="lg:col-span-7 min-w-0"><ScoreTrend analyses={analyses} /></div>
          <div className="lg:col-span-5 min-w-0">
            {picked.length === 2 ? (
              <CompareCard before={picked[0]} after={picked[1]} onClose={() => setSelected([])} />
            ) : (
              <div className="soft-card p-5 h-full flex flex-col justify-center">
                <h2 className="text-sm font-semibold text-ink-800">Compare two scans</h2>
                <p className="text-sm text-ink-500 mt-1.5">
                  Tick the box on any two scans below to see how your AI, ATS and keyword scores changed, and which keywords you gained or lost.
                </p>
                <p className="text-xs font-mono text-ink-400 mt-3">{picked.length}/2 selected</p>
              </div>
            )}
          </div>
        </div>
      )}

      <div className="space-y-3">
        {analyses.map((a) => {
          const expanded = expandedId === a.id;
          const hasKeywordBank = a.matchedKeywords?.length > 0 || a.missingKeywords?.length > 0;

          return (
            <div key={a.id} className="soft-card overflow-hidden">
              <div className="flex items-center">
              <label className="pl-4 sm:pl-5 pr-1 py-3.5 shrink-0 cursor-pointer" title="Select to compare">
                <input
                  type="checkbox"
                  checked={selected.includes(a.id)}
                  onChange={() => toggleSelect(a.id)}
                  className="h-4 w-4 accent-brand-500"
                  aria-label={`Compare ${a.targetRole}`}
                />
              </label>
              <button
                onClick={() => setExpandedId(expanded ? null : a.id)}
                className="flex-1 min-w-0 flex items-center justify-between px-3 sm:px-4 py-3.5 text-left"
              >
                <div className="min-w-0 flex-1 pr-3">
                  <div className="font-medium text-ink-800 truncate">{a.targetRole}</div>
                  <div className="text-xs font-mono text-ink-400">
                    {new Date(a.createdAt).toLocaleString()}
                  </div>
                </div>
                <div className="flex items-center gap-4 shrink-0">
                  <div className="text-right">
                    <span className={`text-sm font-mono font-semibold ${scoreColorClass(a.overallScore)}`}>
                      {a.overallScore}/100
                    </span>
                    {hasKeywordBank && (
                      <div className="text-xs font-mono text-ink-400">{Math.round(a.keywordMatchPercentage)}% match</div>
                    )}
                  </div>
                  <svg
                    xmlns="http://www.w3.org/2000/svg"
                    className={`h-4 w-4 text-ink-400 transition-transform ${expanded ? 'rotate-180' : ''}`}
                    fill="none" viewBox="0 0 24 24" stroke="currentColor"
                  >
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 9l-7 7-7-7" />
                  </svg>
                </div>
              </button>
              </div>

              {expanded && (
                <div className="border-t border-ink-100 px-4 sm:px-5 py-5">
                  <AnalysisView analysis={a} />
                </div>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}
