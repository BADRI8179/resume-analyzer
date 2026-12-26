import React, { useState } from 'react';
import api from '../api/axios';
import CopyButton from './CopyButton.jsx';

/** On-demand AI cover letter for one saved analysis. Editable before copying. */
export default function CoverLetter({ analysisId }) {
  const [letter, setLetter] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const generate = async () => {
    setLoading(true);
    setError('');
    try {
      const { data } = await api.post(`/analyses/${analysisId}/cover-letter`);
      setLetter(data.coverLetter);
    } catch (err) {
      setError(err.response?.data?.message || 'Could not generate the cover letter. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="rounded-2xl border border-ink-100 p-4 sm:p-5">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <div className="min-w-0">
          <h3 className="text-sm font-semibold text-ink-800">Cover letter</h3>
          <p className="text-xs text-ink-400 mt-0.5">Uses only facts from your resume. Review and edit before sending.</p>
        </div>
        <button
          type="button" onClick={generate} disabled={loading}
          className="shrink-0 bg-gradient-to-r from-brand-500 to-brand-400 disabled:opacity-60 text-white text-xs font-semibold px-4 py-2 rounded-full shadow-md shadow-brand-100 hover:opacity-90 transition-opacity"
        >
          {loading ? 'Writing…' : letter ? 'Rewrite' : 'Write my cover letter'}
        </button>
      </div>
      {error && <div className="mt-3 text-xs text-grade-weak bg-red-50 border border-red-100 rounded-xl px-3 py-2">{error}</div>}
      {letter && (
        <div className="mt-4">
          <div className="flex justify-end mb-1.5"><CopyButton text={letter} label="Copy letter" /></div>
          <textarea
            value={letter} onChange={(e) => setLetter(e.target.value)} rows={14}
            className="w-full rounded-xl border border-ink-100 px-3 py-2.5 text-sm leading-relaxed text-ink-700 focus:outline-none focus:ring-2 focus:ring-brand-400 resize-y"
          />
        </div>
      )}
    </div>
  );
}
