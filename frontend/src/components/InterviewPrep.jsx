import React, { useState } from 'react';
import api from '../api/axios';

const CATEGORY_STYLE = {
  Technical: 'bg-brand-50 text-brand-600',
  Behavioral: 'bg-green-50 text-green-700',
  'Resume gap': 'bg-amber-50 text-amber-700',
};

/** On-demand, AI-generated interview questions for one saved analysis. */
export default function InterviewPrep({ analysisId }) {
  const [questions, setQuestions] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const generate = async () => {
    setLoading(true);
    setError('');
    try {
      const { data } = await api.post(`/analyses/${analysisId}/interview-prep`);
      setQuestions(data);
    } catch (err) {
      setError(err.response?.data?.message || 'Could not generate questions. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="rounded-2xl border border-ink-100 p-4 sm:p-5">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <div className="min-w-0">
          <h3 className="text-sm font-semibold text-ink-800">Interview prep</h3>
          <p className="text-xs text-ink-400 mt-0.5">
            Questions you're likely to be asked, based on this exact resume and role.
          </p>
        </div>
        <button
          type="button"
          onClick={generate}
          disabled={loading}
          className="shrink-0 bg-gradient-to-r from-brand-500 to-brand-400 disabled:opacity-60 text-white text-xs font-semibold px-4 py-2 rounded-full shadow-md shadow-brand-100 hover:opacity-90 transition-opacity"
        >
          {loading ? 'Generating…' : questions ? 'Regenerate' : 'Generate questions'}
        </button>
      </div>

      {error && (
        <div className="mt-3 text-xs text-grade-weak bg-red-50 border border-red-100 rounded-xl px-3 py-2">{error}</div>
      )}

      {questions && (
        <ol className="mt-4 space-y-3">
          {questions.map((q, i) => (
            <li key={i} className="rounded-xl bg-ink-50/60 p-3.5">
              <div className="flex items-center gap-2 mb-1.5">
                <span className="text-[11px] font-mono text-ink-400">Q{i + 1}</span>
                <span className={`text-[11px] font-semibold rounded-full px-2 py-0.5 ${CATEGORY_STYLE[q.category] || 'bg-ink-50 text-ink-500'}`}>
                  {q.category}
                </span>
              </div>
              <p className="text-sm font-medium text-ink-800 break-words">{q.question}</p>
              {q.tip && <p className="text-xs text-ink-500 mt-1.5 break-words"><span className="font-semibold">Tip:</span> {q.tip}</p>}
            </li>
          ))}
        </ol>
      )}
    </div>
  );
}
