import React, { useRef, useState } from 'react';

const MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024; // 5MB - mirrors the backend limit
const ACCEPTED_EXTENSIONS = ['pdf', 'docx'];

function formatFileSize(bytes) {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}

function getExtension(filename) {
  const parts = filename.split('.');
  return parts.length > 1 ? parts.pop().toLowerCase() : '';
}

export default function ResumeFileInput({ file, onFileSelect, onRemove, error }) {
  const inputRef = useRef(null);
  const [dragActive, setDragActive] = useState(false);
  const [localError, setLocalError] = useState('');

  const validateAndSelect = (selected) => {
    setLocalError('');
    if (!selected) return;

    const extension = getExtension(selected.name);
    if (!ACCEPTED_EXTENSIONS.includes(extension)) {
      setLocalError('Only .pdf and .docx files are supported.');
      return;
    }
    if (selected.size > MAX_FILE_SIZE_BYTES) {
      setLocalError('File is too large. Maximum size is 5MB.');
      return;
    }

    onFileSelect(selected);
  };

  const handleDrop = (e) => {
    e.preventDefault();
    setDragActive(false);
    validateAndSelect(e.dataTransfer.files?.[0]);
  };

  const displayError = error || localError;

  if (file) {
    return (
      <div className="flex items-center justify-between rounded-xl border border-brand-100 px-3 py-2.5 bg-brand-50">
        <div className="flex items-center gap-2 min-w-0">
          <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5 text-brand-500 shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
          </svg>
          <div className="min-w-0">
            <p className="text-sm text-ink-800 truncate">{file.name}</p>
            <p className="text-xs text-ink-400 font-mono">{formatFileSize(file.size)}</p>
          </div>
        </div>
        <button
          type="button"
          onClick={onRemove}
          className="text-xs text-ink-400 hover:text-grade-weak shrink-0 ml-2"
        >
          Remove
        </button>
      </div>
    );
  }

  return (
    <div>
      <div
        onClick={() => inputRef.current?.click()}
        onDragOver={(e) => { e.preventDefault(); setDragActive(true); }}
        onDragLeave={() => setDragActive(false)}
        onDrop={handleDrop}
        className={`flex flex-col items-center justify-center gap-2 rounded-xl border-2 border-dashed px-4 py-8 text-center cursor-pointer transition-colors ${
          dragActive ? 'border-brand-400 bg-brand-50' : 'border-ink-200 hover:bg-ink-50'
        }`}
      >
        <svg xmlns="http://www.w3.org/2000/svg" className="h-8 w-8 text-ink-300" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
        </svg>
        <p className="text-sm text-ink-600">
          <span className="text-brand-600 font-medium">Click to upload</span> or drag and drop
        </p>
        <p className="text-xs text-ink-400">PDF or DOCX, up to 5MB</p>
        <input
          ref={inputRef}
          type="file"
          accept=".pdf,.docx"
          className="hidden"
          onChange={(e) => validateAndSelect(e.target.files?.[0])}
        />
      </div>
      {displayError && <p className="text-xs text-grade-weak mt-1">{displayError}</p>}
    </div>
  );
}
