import React from 'react';
import { RadialBarChart, RadialBar, PolarAngleAxis, ResponsiveContainer } from 'recharts';

function colorForScore(score) {
  if (score >= 80) return '#1B9C6E'; // grade-strong
  if (score >= 60) return '#D68A0C'; // grade-mid
  return '#DB4B5C'; // grade-weak
}

export default function ScoreChart({ label, score }) {
  const data = [{ name: label, value: score, fill: colorForScore(score) }];

  return (
    <div className="flex flex-col items-center">
      <div className="relative w-32 h-32 sm:w-40 sm:h-40 md:w-48 md:h-48 shrink-0">
        <ResponsiveContainer width="100%" height="100%">
          <RadialBarChart
            innerRadius="75%"
            outerRadius="100%"
            data={data}
            startAngle={90}
            endAngle={-270}
          >
            <PolarAngleAxis type="number" domain={[0, 100]} angleAxisId={0} tick={false} />
            <RadialBar background dataKey="value" cornerRadius={20} angleAxisId={0} />
          </RadialBarChart>
        </ResponsiveContainer>

        {/* Absolutely positioned within the relative wrapper above and centered by
            flexbox - stays correctly centered at any size, unlike a fixed negative margin. */}
        <div className="absolute inset-0 flex flex-col items-center justify-center pointer-events-none px-2">
          <div className="text-2xl sm:text-3xl font-mono font-bold text-ink-800 leading-none">
            {Math.round(score)}
          </div>
          <div className="text-[10px] sm:text-xs text-ink-400 tracking-wide text-center mt-1 font-medium">
            {label}
          </div>
        </div>
      </div>
    </div>
  );
}
