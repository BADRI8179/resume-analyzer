import React from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import Footer from '../components/Footer.jsx';

const STATS = [
  { value: '3', label: 'scores per scan', note: 'AI, ATS and keyword match' },
  { value: '80+', label: 'roles covered', note: 'IT and non-IT keyword banks' },
  { value: '8', label: 'tools in one place', note: 'from X-ray to cover letter' },
  { value: 'PDF + DOCX', label: 'upload or paste', note: 'up to 5 MB' },
];

// 4-column bento. Spans are chosen so every row adds up to exactly 4 cells.
const FEATURES = [
  { title: 'Role-aware AI feedback', desc: 'An AI model reads your resume against the exact role you type, not a generic template, and returns a score with strengths, weaknesses and next edits.', span: 'lg:col-span-2', tone: 'brand' },
  { title: 'ATS health check', desc: 'Rule-based checks for contact details, sections, action verbs and measurable results.', span: '' },
  { title: 'Resume X-ray', desc: 'Your own text with keywords, verbs and weak phrases highlighted in place.', span: '' },
  { title: 'Keyword scoring', desc: 'A reproducible match against a curated bank for your role.', span: '' },
  { title: 'Skill-gap roadmap', desc: 'Missing skills ranked by priority, with learning links.', span: '' },
  { title: 'Interview prep', desc: 'Likely questions for this exact resume, each with an answering tip.', span: '' },
  { title: 'Cover letter', desc: 'Drawn only from facts on your resume. Edit, then copy.', span: '' },
  { title: 'History you can compare', desc: 'Every scan is saved. Watch your scores climb on a chart and compare any two scans side by side.', span: 'lg:col-span-2', tone: 'dark' },
  { title: 'Upload, paste, or match a job', desc: 'PDF, DOCX or plain text, plus an optional job description to see exactly which required skills you are missing.', span: 'lg:col-span-2', tone: 'soft' },
];

const STEPS = [
  { title: 'Add your resume', desc: 'Paste text or upload a PDF/DOCX.' },
  { title: 'Name your target role', desc: 'Optionally paste the job posting too.' },
  { title: 'Get three scores', desc: 'AI, ATS and keyword match in seconds.' },
  { title: 'Fix and compare', desc: 'Use the roadmap, rewrite bullets, scan again.' },
];

const STACK = ['Spring Boot 3', 'Spring Security + JWT', 'BCrypt', 'MySQL', 'React + Tailwind', 'Recharts', 'Gemini API', 'Docker'];

const toneClass = {
  brand: 'bg-gradient-to-br from-brand-50 to-pink-50 border-brand-100',
  dark: 'bg-ink-800 border-ink-800 text-white',
  soft: 'bg-brand-50/60 border-brand-100',
};

function HeroPreview() {
  const bars = [
    ['AI score', 82, 'bg-grade-strong'],
    ['ATS health', 90, 'bg-grade-strong'],
    ['Keyword match', 58, 'bg-grade-mid'],
  ];
  return (
    <div className="soft-card p-4 sm:p-5 w-full">
      <div className="flex items-center gap-1.5 mb-4">
        <span className="w-2.5 h-2.5 rounded-full bg-ink-100" />
        <span className="w-2.5 h-2.5 rounded-full bg-ink-100" />
        <span className="w-2.5 h-2.5 rounded-full bg-ink-100" />
        <span className="ml-3 text-xs font-mono text-ink-400 truncate">result - Backend Developer</span>
      </div>

      <div className="space-y-3 mb-4">
        {bars.map(([label, v, color]) => (
          <div key={label}>
            <div className="flex justify-between text-xs mb-1">
              <span className="text-ink-500">{label}</span>
              <span className="font-mono font-semibold text-ink-800">{v}</span>
            </div>
            <div className="h-2 rounded-full bg-ink-50 overflow-hidden">
              <div className={`h-full rounded-full ${color}`} style={{ width: `${v}%` }} />
            </div>
          </div>
        ))}
      </div>

      <div className="rounded-xl bg-ink-50/70 p-3.5 mb-4">
        <p className="text-[11px] font-semibold uppercase tracking-wide text-ink-400 mb-1.5">Resume X-ray</p>
        <p className="text-sm text-ink-600 leading-relaxed">
          <mark className="bg-brand-100 text-brand-700 rounded px-0.5">Built</mark> a ticketing API in{' '}
          <mark className="bg-green-100 text-green-800 rounded px-0.5">Spring Boot</mark> with{' '}
          <mark className="bg-green-100 text-green-800 rounded px-0.5">JWT</mark> auth.{' '}
          <mark className="bg-red-100 text-red-700 rounded px-0.5 underline decoration-wavy decoration-red-400">Worked on</mark> the frontend.
        </p>
      </div>

      <div className="flex flex-wrap gap-1.5">
        {['java', 'spring boot', 'rest api', 'mysql'].map((k) => (
          <span key={k} className="text-xs bg-green-50 text-green-700 border border-green-200 rounded-full px-2.5 py-1">{k}</span>
        ))}
        {['kubernetes', 'aws'].map((k) => (
          <span key={k} className="text-xs bg-red-50 text-red-600 border border-red-100 rounded-full px-2.5 py-1">{k}</span>
        ))}
      </div>
    </div>
  );
}

export default function Home() {
  const { user } = useAuth();
  const primary = user ? { to: '/dashboard', label: 'Open your dashboard' } : { to: '/register', label: 'Analyze your resume free' };

  return (
    <div>
      {/* Hero: copy on the left, live-looking result on the right, no dead space either side */}
      <section className="relative overflow-hidden">
        <div className="absolute inset-0 bg-brand-gradient-soft -z-10" />
        <div className="max-w-6xl mx-auto px-4 sm:px-6 py-12 sm:py-16 lg:py-20 grid lg:grid-cols-2 gap-10 lg:gap-14 items-center">
          <div className="min-w-0">
            <span className="inline-flex items-center gap-1.5 text-xs font-semibold text-brand-600 bg-white border border-brand-100 rounded-full px-3 py-1.5 mb-5 shadow-sm">
              <span className="w-1.5 h-1.5 rounded-full bg-brand-500" />
              AI, ATS and keyword scoring, side by side
            </span>
            <h1 className="text-4xl sm:text-5xl lg:text-6xl font-extrabold text-ink-800 leading-[1.05] tracking-tight">
              Know where your resume <span className="text-gradient">stands</span> before a recruiter does
            </h1>
            <p className="mt-5 text-base sm:text-lg text-ink-500 max-w-xl">
              Paste your resume or upload a PDF/DOCX, name the role you want, and get a score, the exact keywords you are missing,
              interview questions and a cover letter, in seconds.
            </p>
            <div className="mt-7 flex flex-col sm:flex-row gap-3">
              <Link to={primary.to} className="text-center bg-gradient-to-r from-brand-500 to-brand-400 text-white rounded-full px-7 py-3 text-sm font-semibold shadow-lg shadow-brand-200 hover:opacity-90 transition-opacity">
                {primary.label}
              </Link>
              {!user && (
                <Link to="/login" className="text-center bg-white border border-ink-100 text-ink-700 rounded-full px-7 py-3 text-sm font-semibold hover:border-brand-200 transition-colors">
                  Log in
                </Link>
              )}
            </div>
            <ul className="mt-7 flex flex-wrap gap-x-5 gap-y-2 text-sm text-ink-500">
              {['No credit card', 'PDF and DOCX upload', '80+ roles'].map((t) => (
                <li key={t} className="flex items-center gap-1.5">
                  <svg className="h-4 w-4 text-grade-strong shrink-0" viewBox="0 0 20 20" fill="currentColor"><path fillRule="evenodd" d="M16.7 5.3a1 1 0 010 1.4l-7.5 7.5a1 1 0 01-1.4 0L3.3 9.7a1 1 0 111.4-1.4l3.8 3.8 6.8-6.8a1 1 0 011.4 0z" clipRule="evenodd" /></svg>
                  {t}
                </li>
              ))}
            </ul>
          </div>
          <div className="min-w-0 lg:pl-4"><HeroPreview /></div>
        </div>
      </section>

      {/* Stats: one full-width band, four equal cells */}
      <section className="bg-white border-y border-ink-100">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 grid grid-cols-2 lg:grid-cols-4 divide-ink-100 lg:divide-x">
          {STATS.map((s, i) => (
            <div key={s.label} className={`py-6 lg:px-6 first:lg:pl-0 last:lg:pr-0 min-w-0 ${i < 2 ? 'border-b lg:border-b-0 border-ink-100' : ''} ${i % 2 === 0 ? 'pr-4 lg:pr-6' : 'pl-4 lg:pl-6'}`}>
              <div className="text-2xl sm:text-3xl font-extrabold text-brand-600 truncate">{s.value}</div>
              <div className="text-sm font-semibold text-ink-800 mt-1">{s.label}</div>
              <div className="text-xs text-ink-400 mt-0.5">{s.note}</div>
            </div>
          ))}
        </div>
      </section>

      {/* Features: heading and intro share one row, then a gapless bento */}
      <section className="max-w-6xl mx-auto px-4 sm:px-6 py-12 sm:py-16">
        <div className="grid lg:grid-cols-2 gap-4 lg:gap-12 items-end mb-8">
          <h2 className="text-2xl sm:text-4xl font-extrabold text-ink-800 leading-tight">Three scores, and every tool to move them</h2>
          <p className="text-ink-500">
            Most resume tools hand you one opaque number. Here the AI&apos;s read, an ATS readability check and a keyword match sit side by side,
            followed by the tools to act on them.
          </p>
        </div>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 sm:gap-5">
          {FEATURES.map((f) => (
            <div key={f.title} className={`bento-cell soft-card p-5 sm:p-6 ${f.span} ${f.span ? 'sm:col-span-2' : ''} ${f.tone ? toneClass[f.tone] : ''}`}>
              <h3 className={`font-bold mb-2 ${f.tone === 'dark' ? 'text-white' : 'text-ink-800'} ${f.span ? 'text-lg' : ''}`}>{f.title}</h3>
              <p className={`text-sm leading-relaxed ${f.tone === 'dark' ? 'text-ink-200' : 'text-ink-500'}`}>{f.desc}</p>
            </div>
          ))}
        </div>
      </section>

      {/* How it works */}
      <section className="bg-white border-y border-ink-100">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 py-12 sm:py-14">
          <h2 className="text-2xl sm:text-3xl font-extrabold text-ink-800 mb-8">From resume to results in four steps</h2>
          <ol className="grid sm:grid-cols-2 lg:grid-cols-4 gap-4 sm:gap-5">
            {STEPS.map((s, i) => (
              <li key={s.title} className="rounded-2xl bg-ink-50/70 p-5 min-w-0">
                <span className="inline-flex h-8 w-8 items-center justify-center rounded-full bg-gradient-to-br from-brand-500 to-pink-500 text-white text-xs font-bold font-mono mb-3">{i + 1}</span>
                <h3 className="font-bold text-ink-800 text-sm">{s.title}</h3>
                <p className="text-sm text-ink-500 mt-1">{s.desc}</p>
              </li>
            ))}
          </ol>
        </div>
      </section>

      {/* Under the hood: honest replacement for a testimonial */}
      <section className="max-w-6xl mx-auto px-4 sm:px-6 py-12 sm:py-14">
        <div className="grid lg:grid-cols-3 gap-6 items-center">
          <div className="min-w-0">
            <h2 className="text-xl sm:text-2xl font-extrabold text-ink-800">Built like a real product</h2>
            <p className="text-sm text-ink-500 mt-2">
              Secured with JWT and BCrypt, validated on client and server, containerised with Docker. The AI key never reaches your browser.
            </p>
          </div>
          <div className="lg:col-span-2 flex flex-wrap gap-2">
            {STACK.map((t) => (
              <span key={t} className="text-sm font-medium text-ink-700 bg-white border border-ink-100 rounded-full px-4 py-2 shadow-sm">{t}</span>
            ))}
          </div>
        </div>
      </section>

      {/* CTA */}
      <section className="max-w-6xl mx-auto px-4 sm:px-6 pb-14">
        <div className="rounded-3xl bg-brand-gradient px-6 py-10 sm:py-12 flex flex-col lg:flex-row items-center justify-between gap-6 text-center lg:text-left">
          <div className="min-w-0">
            <h2 className="text-2xl sm:text-3xl font-extrabold text-white">Ready to see where you stand?</h2>
            <p className="text-white/85 mt-2">Create a free account and run your first scan in under a minute.</p>
          </div>
          <Link to={user ? '/dashboard' : '/register'} className="shrink-0 bg-white text-brand-600 rounded-full px-8 py-3 text-sm font-semibold hover:bg-brand-50 transition-colors">
            {user ? 'Open dashboard' : 'Get started'}
          </Link>
        </div>
      </section>

      <Footer />
    </div>
  );
}
