import React from 'react';
import { Link } from 'react-router-dom';

export default function Footer() {
  return (
    <footer className="bg-ink-900 mt-16 rounded-t-3xl">
      <div className="max-w-6xl mx-auto px-4 sm:px-6 py-12 grid grid-cols-2 sm:grid-cols-4 gap-8">
        <div className="col-span-2 sm:col-span-1">
          <div className="flex items-center gap-2 mb-3">
            <div className="w-6 h-6 rounded-lg bg-gradient-to-br from-brand-400 to-pink-400" />
            <span className="font-semibold text-sm text-white">Resume Scanner</span>
          </div>
          <p className="text-sm text-ink-400 leading-relaxed">
            AI feedback and keyword scoring for the role you're actually applying to.
          </p>
        </div>
        <div>
          <p className="text-xs font-semibold text-brand-300 uppercase tracking-wide mb-3">Product</p>
          <ul className="space-y-2 text-sm text-ink-300">
            <li><Link to="/dashboard" className="hover:text-white transition-colors">Analyze a resume</Link></li>
            <li><Link to="/history" className="hover:text-white transition-colors">Your history</Link></li>
          </ul>
        </div>
        <div>
          <p className="text-xs font-semibold text-brand-300 uppercase tracking-wide mb-3">Account</p>
          <ul className="space-y-2 text-sm text-ink-300">
            <li><Link to="/login" className="hover:text-white transition-colors">Log in</Link></li>
            <li><Link to="/register" className="hover:text-white transition-colors">Sign up</Link></li>
          </ul>
        </div>
        <div>
          <p className="text-xs font-semibold text-brand-300 uppercase tracking-wide mb-3">Built with</p>
          <ul className="space-y-2 text-sm text-ink-300">
            <li>Spring Boot &amp; React</li>
            <li>Gemini API</li>
          </ul>
        </div>
      </div>
      <div className="border-t border-ink-700 py-4 text-center text-xs text-ink-500">
        © {new Date().getFullYear()} Resume Scanner. Built for demonstration purposes.
      </div>
    </footer>
  );
}
