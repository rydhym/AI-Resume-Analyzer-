import React, { useState, useRef } from 'react';

export default function UploadPanel({ onAnalyze, error }) {
  const [file, setFile] = useState(null);
  const [jobDesc, setJobDesc] = useState('');
  const [dragging, setDragging] = useState(false);
  const inputRef = useRef();

  const handleFile = (f) => {
    if (!f) return;
    setFile(f);
  };

  const handleDrop = (e) => {
    e.preventDefault();
    setDragging(false);
    handleFile(e.dataTransfer.files[0]);
  };

  const mono = "'JetBrains Mono', monospace";

  return (
    <div>
      {/* Drop zone */}
      <div
        onClick={() => inputRef.current.click()}
        onDragOver={(e) => { e.preventDefault(); setDragging(true); }}
        onDragLeave={() => setDragging(false)}
        onDrop={handleDrop}
        style={{
          border: `1px dashed ${dragging ? '#00e5a0' : '#ffffff20'}`,
          borderRadius: 12, padding: '2.5rem 2rem', textAlign: 'center',
          cursor: 'pointer', background: dragging ? '#00e5a010' : '#111118',
          transition: 'all 0.2s',
        }}
      >
        <input
          ref={inputRef}
          type="file"
          accept=".pdf,.txt,.docx"
          style={{ display: 'none' }}
          onChange={(e) => handleFile(e.target.files[0])}
        />
        {/* Icon */}
        <div style={{
          width: 52, height: 52, border: '1px solid #ffffff20', borderRadius: 10,
          display: 'flex', alignItems: 'center', justifyContent: 'center',
          margin: '0 auto 1rem', background: '#16161f',
        }}>
          <svg width="22" height="22" viewBox="0 0 24 24" fill="none"
            stroke="#505068" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
            <polyline points="16,16 12,12 8,16" />
            <line x1="12" y1="12" x2="12" y2="21" />
            <path d="M20.39 18.39A5 5 0 0 0 18 9h-1.26A8 8 0 1 0 3 16.3" />
          </svg>
        </div>
        <h3 style={{ fontSize: 15, fontWeight: 600, marginBottom: 6 }}>Drop your resume here</h3>
        <p style={{ fontSize: 13, color: '#9090a8' }}>or click to browse files</p>
        <p style={{ fontFamily: mono, fontSize: 11, color: '#505068', marginTop: 8 }}>
          // PDF · TXT · DOCX — max 5MB
        </p>
      </div>

      {/* File chip */}
      {file && (
        <div style={{
          display: 'inline-flex', alignItems: 'center', gap: 8, marginTop: 12,
          background: '#00e5a010', border: '1px solid #00b37d', color: '#00e5a0',
          borderRadius: 6, padding: '6px 12px', fontSize: 12, fontFamily: mono,
        }}>
          <svg width="12" height="12" viewBox="0 0 24 24" fill="none"
            stroke="currentColor" strokeWidth="2">
            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
            <polyline points="14,2 14,8 20,8" />
          </svg>
          {file.name}
          <span
            onClick={(e) => { e.stopPropagation(); setFile(null); }}
            style={{ cursor: 'pointer', opacity: 0.6, fontSize: 13, marginLeft: 4 }}
          >✕</span>
        </div>
      )}

      {/* Job description */}
      <label style={{
        fontFamily: mono, fontSize: 12, color: '#505068',
        letterSpacing: '0.05em', display: 'block', marginBottom: 6, marginTop: '1.25rem',
      }}>
        // JOB_DESCRIPTION <span style={{ color: '#505068' }}>(optional)</span>
      </label>
      <textarea
        value={jobDesc}
        onChange={(e) => setJobDesc(e.target.value)}
        placeholder="Paste the full job posting here for match scoring..."
        style={{
          width: '100%', minHeight: 90, resize: 'vertical',
          fontFamily: mono, fontSize: 12,
          border: '1px solid #ffffff20', borderRadius: 8,
          padding: '10px 12px', background: '#16161f',
          color: '#f0f0f5', lineHeight: 1.7, outline: 'none',
        }}
        onFocus={e => e.target.style.borderColor = '#00e5a0'}
        onBlur={e => e.target.style.borderColor = '#ffffff20'}
      />

      {/* Error */}
      {error && (
        <div style={{
          background: '#ff4d6d12', border: '1px solid #ff4d6d',
          borderRadius: 6, padding: '10px 14px', fontFamily: mono,
          fontSize: 12, color: '#ff4d6d', marginTop: 10,
        }}>
          // ERR: {error}
        </div>
      )}

      {/* Submit button */}
      <button
        disabled={!file}
        onClick={() => onAnalyze(file, jobDesc)}
        style={{
          width: '100%', marginTop: '1.25rem', padding: 12,
          background: file ? '#00e5a0' : '#00e5a030',
          color: file ? '#000' : '#00e5a060',
          border: 'none', borderRadius: 8, fontSize: 14,
          fontWeight: 600, cursor: file ? 'pointer' : 'not-allowed',
          letterSpacing: '0.02em', transition: 'all 0.15s',
          fontFamily: "'Syne', sans-serif",
        }}
      >
        Run analysis →
      </button>
    </div>
  );
}
