import React, { useMemo } from 'react';

const esc = (s) => s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');

/**
 * "X-ray" view of the resume: matched keywords in green, strong action verbs in indigo,
 * weak phrases in red. Purely deterministic, built from the analysis data.
 */
export default function ResumeXray({ analysis }) {
  const parts = useMemo(() => {
    const text = analysis.resumeText || '';
    const kinds = new Map(); // lower-cased term -> kind
    (analysis.ats?.actionVerbs || []).forEach((t) => kinds.set(t.toLowerCase(), 'verb'));
    (analysis.matchedKeywords || []).forEach((t) => kinds.set(t.toLowerCase(), 'keyword'));
    (analysis.jdMatch?.matched || []).forEach((t) => kinds.set(t.toLowerCase(), 'keyword'));
    (analysis.ats?.weakPhrases || []).forEach((t) => kinds.set(t.toLowerCase(), 'weak'));
    if (!text || kinds.size === 0) return [{ text, kind: null }];

    const terms = [...kinds.keys()].sort((a, b) => b.length - a.length);
    const re = new RegExp(`(?<![A-Za-z0-9])(${terms.map(esc).join('|')})(?![A-Za-z0-9])`, 'gi');
    const out = [];
    let last = 0;
    for (const m of text.matchAll(re)) {
      if (m.index > last) out.push({ text: text.slice(last, m.index), kind: null });
      out.push({ text: m[0], kind: kinds.get(m[0].toLowerCase()) });
      last = m.index + m[0].length;
    }
    if (last < text.length) out.push({ text: text.slice(last), kind: null });
    return out;
  }, [analysis]);

  const style = {
    keyword: 'bg-green-100 text-green-800',
    verb: 'bg-brand-100 text-brand-700',
    weak: 'bg-red-100 text-red-700 underline decoration-wavy decoration-red-400',
  };

  return (
    <div className="rounded-2xl border border-ink-100 p-4 sm:p-5">
      <div className="flex flex-wrap items-center gap-x-4 gap-y-1.5 mb-3">
        <h3 className="text-sm font-semibold text-ink-800 mr-2">Resume X-ray</h3>
        <span className="text-xs"><mark className="bg-green-100 text-green-800 rounded px-1">keyword</mark> matches the role or job</span>
        <span className="text-xs"><mark className="bg-brand-100 text-brand-700 rounded px-1">verb</mark> strong action verb</span>
        <span className="text-xs"><mark className="bg-red-100 text-red-700 rounded px-1">phrase</mark> weak or cliche</span>
      </div>
      <pre className="whitespace-pre-wrap break-words font-sans text-sm leading-relaxed text-ink-600 bg-ink-50/60 rounded-xl p-4 max-h-96 overflow-auto">
        {parts.map((p, i) =>
          p.kind ? (
            <mark key={i} className={`rounded px-0.5 ${style[p.kind]}`}>{p.text}</mark>
          ) : (
            <React.Fragment key={i}>{p.text}</React.Fragment>
          )
        )}
      </pre>
    </div>
  );
}
