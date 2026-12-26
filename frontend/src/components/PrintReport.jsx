import React from 'react';

const STATUS_WORD = { PASS: 'Pass', WARN: 'Improve', FAIL: 'Fix' };

/** Plain, ink-friendly summary shown only when the page is printed or saved as PDF. */
export default function PrintReport({ analysis: a }) {
  const List = ({ title, items }) => (
    <section className="mb-4 break-inside-avoid">
      <h3 className="text-sm font-bold text-black mb-1">{title}</h3>
      <ul className="list-disc list-inside text-sm text-black space-y-0.5">
        {(items || []).map((s, i) => <li key={i}>{s}</li>)}
      </ul>
    </section>
  );

  return (
    <div className="text-black">
      <h1 className="text-2xl font-bold">Resume analysis report</h1>
      <p className="text-sm mb-5">
        Target role: <strong>{a.targetRole}</strong> &middot; {new Date(a.createdAt).toLocaleDateString()}
      </p>

      <div className="grid grid-cols-3 gap-3 mb-5">
        {[['AI score', a.overallScore], ['ATS score', a.ats?.score ?? 0], ['Keyword match', `${Math.round(a.keywordMatchPercentage)}%`]].map(([l, v]) => (
          <div key={l} className="border border-black rounded p-3 text-center">
            <div className="text-2xl font-bold">{v}</div>
            <div className="text-xs">{l}</div>
          </div>
        ))}
      </div>

      <List title="Strengths" items={a.strengths} />
      <List title="Weaknesses" items={a.weaknesses} />
      <List title="Suggestions" items={a.suggestions} />

      {a.ats && (
        <section className="mb-4 break-inside-avoid">
          <h3 className="text-sm font-bold mb-1">ATS health check</h3>
          <ul className="text-sm space-y-0.5">
            {a.ats.checks.map((c) => (
              <li key={c.label}><strong>{c.label}</strong> ({STATUS_WORD[c.status] || c.status}): {c.detail}</li>
            ))}
          </ul>
        </section>
      )}

      <List title="Matched keywords" items={[(a.matchedKeywords || []).join(', ') || 'None']} />
      <List title="Missing keywords" items={[(a.missingKeywords || []).join(', ') || 'None']} />
      {a.jdMatch && a.jdMatch.totalTerms > 0 && (
        <List title={`Job description gaps (${Math.round(a.jdMatch.percentage)}% match)`} items={[a.jdMatch.missing.join(', ') || 'None']} />
      )}
    </div>
  );
}
