import React, { useState } from 'react';
import ScoreChart from './ScoreChart.jsx';
import AtsPanel from './AtsPanel.jsx';
import JdMatchPanel from './JdMatchPanel.jsx';
import InterviewPrep from './InterviewPrep.jsx';
import ResumeXray from './ResumeXray.jsx';
import Roadmap from './Roadmap.jsx';
import CoverLetter from './CoverLetter.jsx';
import PrintReport from './PrintReport.jsx';

const TABS = [
  { id: 'overview', label: 'Overview' },
  { id: 'ats', label: 'ATS & match' },
  { id: 'xray', label: 'X-ray' },
  { id: 'roadmap', label: 'Roadmap' },
  { id: 'interview', label: 'Interview' },
  { id: 'letter', label: 'Cover letter' },
];

function BulletList({ title, items = [], color, wide = false }) {
  return (
    <div className={`min-w-0 rounded-xl bg-ink-50/60 p-4 ${wide ? 'sm:col-span-2' : ''}`}>
      <h3 className={`text-sm font-semibold mb-2 ${color}`}>{title}</h3>
      <ul className="space-y-2 text-sm leading-relaxed text-ink-600 list-disc pl-4">
        {items.map((s, i) => <li key={i} className="break-words">{s}</li>)}
      </ul>
    </div>
  );
}

function Chips({ title, items, cls }) {
  return (
    <div className="min-w-0">
      <h3 className="text-sm font-semibold text-ink-700 mb-2">{title}</h3>
      <div className="flex flex-wrap gap-1.5">
        {items.map((k, i) => <span key={i} className={`text-xs border rounded-full px-2.5 py-1 ${cls}`}>{k}</span>)}
      </div>
    </div>
  );
}

/** Everything about one analysis, split into tabs so it never turns into one long scroll. */
export default function AnalysisView({ analysis: a, printable = false }) {
  const [tab, setTab] = useState('overview');
  const hasBank = a.matchedKeywords?.length > 0 || a.missingKeywords?.length > 0;

  const total = (a.matchedKeywords?.length || 0) + (a.missingKeywords?.length || 0);
  const addCount = Math.min(3, a.missingKeywords?.length || 0);
  const projected = total > 0 ? Math.round(((a.matchedKeywords.length + addCount) * 100) / total) : 0;

  return (
    <div>
      {printable && (
        <div className="hidden print:block">
          <PrintReport analysis={a} />
        </div>
      )}
      <div className={printable ? 'print:hidden' : ''}>
      <div className="grid grid-cols-3 gap-2 sm:gap-6 items-start justify-items-center mb-5">
        <ScoreChart label="AI Score" score={a.overallScore} />
        <ScoreChart label="Keywords" score={a.keywordMatchPercentage} />
        <ScoreChart label="ATS" score={a.ats?.score ?? 0} />
      </div>

      <div role="tablist" className="grid grid-cols-3 sm:flex gap-1 rounded-2xl sm:rounded-full bg-ink-50 p-1 mb-4">
        {TABS.map((t) => (
          <button
            key={t.id} role="tab" aria-selected={tab === t.id} onClick={() => setTab(t.id)}
            className={`grow text-xs sm:text-sm font-medium rounded-full px-2 py-2 transition-colors whitespace-nowrap ${
              tab === t.id ? 'bg-white text-brand-600 shadow-sm' : 'text-ink-400 hover:text-ink-600'
            }`}
          >
            {t.label}
          </button>
        ))}
      </div>

      {tab === 'overview' && (
        <div className="space-y-5">
          <div className="grid sm:grid-cols-2 gap-3">
            <BulletList title="Strengths" items={a.strengths} color="text-grade-strong" />
            <BulletList title="Weaknesses" items={a.weaknesses} color="text-grade-weak" />
            <BulletList title="Suggestions" items={a.suggestions} color="text-brand-600" wide />
          </div>
          {hasBank ? (
            <div className="border-t border-ink-100 pt-5">
              {a.keywordBankRole && a.keywordBankRole.toLowerCase() !== a.targetRole.toLowerCase() && (
                <p className="text-xs text-ink-400 mb-3">
                  No exact keyword bank for "{a.targetRole}", scored against the closest match: "{a.keywordBankRole}".
                </p>
              )}
              {addCount > 0 && (
                <div className="mb-5 rounded-xl bg-brand-50 border border-brand-100 px-4 py-3 text-sm text-ink-700">
                  <span className="font-semibold text-brand-700">Score simulator:</span> if you truthfully add{' '}
                  <span className="font-semibold">{a.missingKeywords.slice(0, addCount).join(', ')}</span>, your keyword match could go from{' '}
                  <span className="font-mono font-semibold">{Math.round(a.keywordMatchPercentage)}%</span> to{' '}
                  <span className="font-mono font-semibold text-grade-strong">{projected}%</span>.
                </div>
              )}
              <div className="grid sm:grid-cols-2 gap-5">
                <Chips title="Matched keywords" items={a.matchedKeywords} cls="bg-green-50 text-green-700 border-green-200" />
                <Chips title="Missing keywords" items={a.missingKeywords} cls="bg-ink-50 text-ink-400 border-ink-100" />
              </div>
            </div>
          ) : (
            <p className="text-sm text-ink-500 border-t border-ink-100 pt-4">
              No keyword bank exists yet for "{a.targetRole}". The AI and ATS scores still reflect a full review.
            </p>
          )}
        </div>
      )}

      {tab === 'ats' && (
        <div className="grid gap-4 lg:grid-cols-2 items-start">
          <AtsPanel ats={a.ats} />
          {a.jdMatch ? (
            <JdMatchPanel jdMatch={a.jdMatch} />
          ) : (
            <div className="rounded-2xl border border-dashed border-ink-200 p-5 text-sm text-ink-500">
              <h3 className="text-sm font-semibold text-ink-800 mb-1">Job description match</h3>
              Run a new scan with a job posting pasted in to see which of its required skills your resume is missing.
            </div>
          )}
        </div>
      )}

      {tab === 'xray' && <ResumeXray analysis={a} />}
      {tab === 'roadmap' && <Roadmap analysis={a} />}
      {tab === 'interview' && <InterviewPrep analysisId={a.id} />}
      {tab === 'letter' && <CoverLetter analysisId={a.id} />}
      </div>
    </div>
  );
}
