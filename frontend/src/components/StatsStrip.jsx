import React from 'react';

function Stat({ label, value, hint }) {
  return (
    <div className="soft-card px-4 py-3.5 min-w-0">
      <div className="text-[11px] font-semibold uppercase tracking-wide text-ink-400 truncate">{label}</div>
      <div className="text-2xl font-mono font-bold text-ink-800 mt-1 leading-none">{value}</div>
      {hint && <div className="text-[11px] text-ink-400 mt-1.5 truncate">{hint}</div>}
    </div>
  );
}

/** Summary numbers across all of a user's scans. `analyses` is newest first. */
export default function StatsStrip({ analyses }) {
  if (!analyses || analyses.length === 0) return null;
  const best = analyses.reduce((m, a) => (a.overallScore > m.overallScore ? a : m), analyses[0]);
  const withAts = analyses.filter((a) => a.ats);
  const avgAts = withAts.length ? Math.round(withAts.reduce((s, a) => s + a.ats.score, 0) / withAts.length) : 0;
  const change = analyses.length > 1 ? analyses[0].overallScore - analyses[analyses.length - 1].overallScore : null;

  return (
    <div className="grid grid-cols-2 lg:grid-cols-4 gap-3">
      <Stat label="Scans" value={analyses.length} hint="saved in your history" />
      <Stat label="Best AI score" value={best.overallScore} hint={best.targetRole} />
      <Stat label="Average ATS" value={avgAts} hint="rule-based, out of 100" />
      <Stat
        label="Since first scan"
        value={change === null ? '-' : `${change > 0 ? '+' : ''}${change}`}
        hint={change === null ? 'run a second scan' : 'change in AI score'}
      />
    </div>
  );
}
