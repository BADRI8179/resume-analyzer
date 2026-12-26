import React, { useState } from 'react';

/** Small copy-to-clipboard button that confirms with "Copied". */
export default function CopyButton({ text, label = 'Copy' }) {
  const [done, setDone] = useState(false);
  const copy = async () => {
    try {
      await navigator.clipboard.writeText(text);
      setDone(true);
      setTimeout(() => setDone(false), 1600);
    } catch {
      /* clipboard unavailable; the text is still selectable on screen */
    }
  };
  return (
    <button
      type="button"
      onClick={copy}
      className="text-xs font-semibold text-brand-500 hover:text-brand-600 bg-brand-50 hover:bg-brand-100 rounded-full px-3 py-1 transition-colors shrink-0"
    >
      {done ? 'Copied' : label}
    </button>
  );
}
