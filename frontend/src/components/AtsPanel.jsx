import React from 'react';

const STATUS_STYLE = {
  PASS: { dot: 'bg-grade-strong', label: 'Pass', text: 'text-grade-strong' },
  WARN: { dot: 'bg-grade-mid', label: 'Improve', text: 'text-grade-mid' },
  FAIL: { dot: 'bg-grade-weak', label: 'Fix', text: 'text-grade-weak' },
};

function scoreText(score) {
  if (score >= 80) return 'text-grade-strong';
  if (score >= 60) return 'text-grade-mid';
  return 'text-grade-weak';
}

/** Deterministic ATS health check: same resume text always gives the same checklist. */
export default function AtsPanel({ ats }) {
  if (!ats) return null;
  return (
    <div className="rounded-2xl border border-ink-100 p-4 sm:p-5">
      <div className="flex items-start justify-between gap-3 mb-3">
        <div className="min-w-0">
          <h3 className="text-sm font-semibold text-ink-800">ATS health check</h3>
          <p className="text-xs text-ink-400 mt-0.5">
            Rule-based, no AI: how easily applicant-tracking software can read your resume.
          </p>
        </div>
        <div className="shrink-0 text-right">
          <div className={`text-2xl font-mono font-bold leading-none ${scoreText(ats.score)}`}>{ats.score}</div>
          <div className="text-[10px] text-ink-400 mt-1">/ 100</div>
        </div>
      </div>

      <ul className="divide-y divide-ink-100">
        {ats.checks.map((c) => {
          const st = STATUS_STYLE[c.status] || STATUS_STYLE.WARN;
          return (
            <li key={c.label} className="py-2.5 flex items-start gap-3">
              <span className={`mt-1.5 h-2 w-2 rounded-full shrink-0 ${st.dot}`} />
              <div className="min-w-0 flex-1">
                <div className="flex items-center justify-between gap-2">
                  <span className="text-sm font-medium text-ink-700">{c.label}</span>
                  <span className={`text-[11px] font-semibold ${st.text}`}>{st.label}</span>
                </div>
                <p className="text-xs text-ink-500 mt-0.5 break-words">{c.detail}</p>
              </div>
            </li>
          );
        })}
      </ul>
    </div>
  );
}
