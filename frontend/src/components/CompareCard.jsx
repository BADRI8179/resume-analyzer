import React from 'react';

function Delta({ label, from, to, suffix = '' }) {
  const diff = Math.round(to - from);
  const color = diff > 0 ? 'text-grade-strong' : diff < 0 ? 'text-grade-weak' : 'text-ink-400';
  const sign = diff > 0 ? '+' : '';
  return (
    <div className="rounded-xl bg-ink-50/60 p-3 text-center min-w-0">
      <div className="text-[11px] text-ink-400 mb-1 truncate">{label}</div>
      <div className="text-xs font-mono text-ink-500">
        {Math.round(from)}{suffix} → {Math.round(to)}{suffix}
      </div>
      <div className={`text-lg font-mono font-bold ${color}`}>{sign}{diff}{suffix}</div>
    </div>
  );
}

/** Side-by-side comparison of two analyses: `before` is the older one, `after` the newer. */
export default function CompareCard({ before, after, onClose }) {
  const beforeSet = new Set(before.matchedKeywords || []);
  const afterSet = new Set(after.matchedKeywords || []);
  const gained = [...afterSet].filter((k) => !beforeSet.has(k));
  const lost = [...beforeSet].filter((k) => !afterSet.has(k));

  return (
    <div className="soft-card p-4 sm:p-5 h-full border-brand-200">
      <div className="flex items-start justify-between gap-3 mb-3">
        <div className="min-w-0">
          <h2 className="text-sm font-semibold text-ink-800">Comparison</h2>
          <p className="text-xs text-ink-400 mt-0.5 truncate">
            {new Date(before.createdAt).toLocaleDateString()} → {new Date(after.createdAt).toLocaleDateString()}
          </p>
        </div>
        <button onClick={onClose} className="text-xs text-ink-400 hover:text-ink-700 shrink-0">Clear</button>
      </div>

      <div className="grid grid-cols-3 gap-2 sm:gap-3 mb-4">
        <Delta label="AI score" from={before.overallScore} to={after.overallScore} />
        <Delta label="ATS score" from={before.ats?.score ?? 0} to={after.ats?.score ?? 0} />
        <Delta label="Keyword match" from={before.keywordMatchPercentage ?? 0} to={after.keywordMatchPercentage ?? 0} suffix="%" />
      </div>

      {(gained.length > 0 || lost.length > 0) && (
        <div className="grid sm:grid-cols-2 gap-4 text-sm">
          <div>
            <h4 className="text-xs font-semibold text-grade-strong mb-1.5">Keywords gained</h4>
            <div className="flex flex-wrap gap-1.5">
              {gained.length === 0 && <span className="text-xs text-ink-400">None</span>}
              {gained.map((k) => (
                <span key={k} className="text-xs bg-green-50 text-green-700 border border-green-200 rounded-full px-2.5 py-1">{k}</span>
              ))}
            </div>
          </div>
          <div>
            <h4 className="text-xs font-semibold text-grade-weak mb-1.5">Keywords lost</h4>
            <div className="flex flex-wrap gap-1.5">
              {lost.length === 0 && <span className="text-xs text-ink-400">None</span>}
              {lost.map((k) => (
                <span key={k} className="text-xs bg-red-50 text-red-600 border border-red-100 rounded-full px-2.5 py-1">{k}</span>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
