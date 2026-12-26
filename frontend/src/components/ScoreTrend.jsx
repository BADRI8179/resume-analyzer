import React from 'react';
import { LineChart, Line, XAxis, YAxis, Tooltip, CartesianGrid, ResponsiveContainer, Legend } from 'recharts';

/** Score progress over time (oldest to newest). Needs at least two analyses to be useful. */
export default function ScoreTrend({ analyses }) {
  if (!analyses || analyses.length < 2) return null;

  const data = [...analyses].reverse().map((a, i) => ({
    n: i + 1,
    date: new Date(a.createdAt).toLocaleDateString(undefined, { month: 'short', day: 'numeric' }),
    role: a.targetRole,
    'AI score': a.overallScore,
    'ATS score': a.ats?.score ?? null,
    'Keyword %': Math.round(a.keywordMatchPercentage ?? 0),
  }));

  return (
    <div className="soft-card p-4 sm:p-5 h-full">
      <h2 className="text-sm font-semibold text-ink-800">Your progress</h2>
      <p className="text-xs text-ink-400 mt-0.5 mb-3">Each point is one scan, oldest to newest.</p>
      <div className="h-56 w-full">
        <ResponsiveContainer width="100%" height="100%">
          <LineChart data={data} margin={{ top: 5, right: 12, left: -20, bottom: 0 }}>
            <CartesianGrid strokeDasharray="3 3" stroke="#EFEEF9" />
            <XAxis dataKey="date" tick={{ fontSize: 11 }} />
            <YAxis domain={[0, 100]} tick={{ fontSize: 11 }} />
            <Tooltip
              labelFormatter={(_, p) => (p && p[0] ? `${p[0].payload.role} (${p[0].payload.date})` : '')}
              contentStyle={{ fontSize: 12, borderRadius: 12 }}
            />
            <Legend wrapperStyle={{ fontSize: 12 }} />
            <Line type="monotone" dataKey="AI score" stroke="#7C5CFA" strokeWidth={2.5} dot={{ r: 3 }} />
            <Line type="monotone" dataKey="ATS score" stroke="#EC4899" strokeWidth={2.5} dot={{ r: 3 }} connectNulls />
            <Line type="monotone" dataKey="Keyword %" stroke="#1B9C6E" strokeWidth={2} strokeDasharray="5 4" dot={{ r: 3 }} />
          </LineChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
}
