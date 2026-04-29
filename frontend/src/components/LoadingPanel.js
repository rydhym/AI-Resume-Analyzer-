import React from 'react';

export default function LoadingPanel({ message }) {
  const mono = "'JetBrains Mono', monospace";

  return (
    <>
      <style>{`
        @keyframes spin { to { transform: rotate(360deg); } }
        .spin-ring::before {
          content: '';
          position: absolute;
          inset: -1px;
          border-radius: 50%;
          border: 2px solid transparent;
          border-top-color: #00e5a0;
          animation: spin 1s linear infinite;
        }
      `}</style>
      <div style={{ textAlign: 'center', padding: '4rem 0' }}>
        {/* Spinner */}
        <div className="spin-ring" style={{
          width: 64, height: 64, borderRadius: '50%',
          border: '1px solid #ffffff12', position: 'relative',
          display: 'flex', alignItems: 'center', justifyContent: 'center',
          margin: '0 auto 1.5rem',
        }}>
          <div style={{
            width: 40, height: 40, borderRadius: '50%',
            border: '1px solid #ffffff12',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
          }}>
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none"
              stroke="#00e5a0" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
              <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
              <polyline points="14,2 14,8 20,8" />
            </svg>
          </div>
        </div>

        <h3 style={{ fontSize: 16, fontWeight: 600, marginBottom: 6 }}>
          {message.title || 'Scanning resume...'}
        </h3>
        <p style={{ fontFamily: mono, fontSize: 12, color: '#505068' }}>
          {message.sub || '// processing'}
        </p>

        {/* Progress bar */}
        <div style={{
          height: 2, background: '#ffffff12', borderRadius: 1,
          margin: '1.5rem auto 0', maxWidth: 200, overflow: 'hidden',
        }}>
          <div style={{
            height: '100%', background: '#00e5a0', borderRadius: 1,
            width: `${message.progress || 0}%`, transition: 'width 0.4s ease',
          }} />
        </div>
      </div>
    </>
  );
}
