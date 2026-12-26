import React from 'react';

/** Shows how well the resume covers the skills a pasted job description asks for. */
export default function JdMatchPanel({ jdMatch }) {
  if (!jdMatch) return null;
  const pct = Math.round(jdMatch.percentage);
  const color = pct >= 70 ? 'text-grade-strong' : pct >= 40 ? 'text-grade-mid' : 'text-grade-weak';
  const bar = pct >= 70 ? 'bg-grade-strong' : pct >= 40 ? 'bg-grade-mid' : 'bg-grade-weak';

  return (
    <div className="rounded-2xl border border-ink-100 p-4 sm:p-5">
      <div className="flex items-start justify-between gap-3 mb-3">
        <div className="min-w-0">
          <h3 className="text-sm font-semibold text-ink-800">Job description match</h3>
          <p className="text-xs text-ink-400 mt-0.5">
            Skills the posting asks for that your resume does or doesn't mention.
          </p>
        </div>
        <div className={`shrink-0 text-2xl font-mono font-bold leading-none ${color}`}>{pct}%</div>
      </div>

      {jdMatch.totalTerms === 0 ? (
        <p className="text-sm text-ink-500">
          Couldn't pick out specific skills from that job description. Try pasting the full requirements section.
        </p>
      ) : (
        <>
          <div className="h-2 rounded-full bg-ink-50 overflow-hidden mb-4">
            <div className={`h-full rounded-full ${bar}`} style={{ width: `${pct}%` }} />
          </div>
          <div className="grid sm:grid-cols-2 gap-4">
            <div>
              <h4 className="text-xs font-semibold text-ink-700 mb-1.5">You have ({jdMatch.matched.length})</h4>
              <div className="flex flex-wrap gap-1.5">
                {jdMatch.matched.map((k) => (
                  <span key={k} className="text-xs bg-green-50 text-green-700 border border-green-200 rounded-full px-2.5 py-1">
                    {k}
                  </span>
                ))}
              </div>
            </div>
            <div>
              <h4 className="text-xs font-semibold text-ink-700 mb-1.5">Gaps to address ({jdMatch.missing.length})</h4>
              <div className="flex flex-wrap gap-1.5">
                {jdMatch.missing.map((k) => (
                  <span key={k} className="text-xs bg-red-50 text-red-600 border border-red-100 rounded-full px-2.5 py-1">
                    {k}
                  </span>
                ))}
              </div>
            </div>
          </div>
        </>
      )}
    </div>
  );
}
