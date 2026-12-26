import React from 'react';

/** Turns missing keywords into a prioritised learning list with search links. */
export default function Roadmap({ analysis }) {
  const jdGaps = analysis.jdMatch?.missing || [];
  const bankGaps = (analysis.missingKeywords || []).filter((k) => !jdGaps.includes(k));
  const items = [
    ...jdGaps.map((k) => ({ skill: k, priority: 'High', why: 'Asked for in the job description' })),
    ...bankGaps.map((k) => ({ skill: k, priority: 'Medium', why: `Common for ${analysis.keywordBankRole || analysis.targetRole} roles` })),
  ].slice(0, 12);

  const badge = { High: 'bg-red-50 text-red-600 border-red-100', Medium: 'bg-amber-50 text-amber-700 border-amber-100' };

  if (items.length === 0) {
    return (
      <div className="rounded-2xl border border-ink-100 p-5 text-sm text-ink-500">
        No skill gaps found for this scan. Nice work.
      </div>
    );
  }

  return (
    <div className="rounded-2xl border border-ink-100 p-4 sm:p-5">
      <h3 className="text-sm font-semibold text-ink-800">Skill-gap roadmap</h3>
      <p className="text-xs text-ink-400 mt-0.5 mb-3">
        Build a small project with each skill first, then add it to your resume. Only list what you can talk about in an interview.
      </p>
      <ol className="grid sm:grid-cols-2 gap-3">
        {items.map((it, i) => (
          <li key={it.skill} className="rounded-xl bg-ink-50/60 p-3.5 flex flex-col gap-2 min-w-0">
            <div className="flex items-center justify-between gap-2">
              <span className="text-sm font-semibold text-ink-800 truncate">{i + 1}. {it.skill}</span>
              <span className={`text-[11px] font-semibold border rounded-full px-2 py-0.5 shrink-0 ${badge[it.priority]}`}>{it.priority}</span>
            </div>
            <p className="text-xs text-ink-500">{it.why}</p>
            <div className="flex gap-3 text-xs font-semibold">
              <a
                className="text-brand-500 hover:text-brand-600"
                href={`https://www.google.com/search?q=${encodeURIComponent(`learn ${it.skill} tutorial for beginners`)}`}
                target="_blank" rel="noreferrer"
              >Learn it</a>
              <a
                className="text-brand-500 hover:text-brand-600"
                href={`https://www.google.com/search?q=${encodeURIComponent(`${it.skill} project ideas for ${analysis.targetRole}`)}`}
                target="_blank" rel="noreferrer"
              >Project ideas</a>
            </div>
          </li>
        ))}
      </ol>
    </div>
  );
}
