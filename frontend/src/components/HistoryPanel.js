import React, { useEffect, useState } from 'react';

const mono = "'JetBrains Mono', monospace";
const display = "'Syne', sans-serif";

function scoreColor(n) {
  return n >= 70 ? '#00e5a0' : n >= 45 ? '#f5a623' : '#ff4d6d';
}

export default function HistoryPanel({ onViewResult, onBack, token }) {
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchHistory();
  }, []);

  const fetchHistory = async () => {
    try {
      const res = await fetch('/api/history', {
        headers: { 'Authorization': `Bearer ${token}` },
      });
      const data = await res.json();
      setHistory(data.history || []);
    } catch (err) {
      setError('Failed to load history.');
    }
    setLoading(false);
  };

  const viewAnalysis = async (id) => {
    try {
      const res = await fetch(`/api/history/${id}`, {
        headers: { 'Authorization': `Bearer ${token}` },
      });
      const data = await res.json();
      if (data.success) {
        onViewResult(data.data);
      }
    } catch (err) {
      setError('Failed to load analysis.');
    }
  };

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: '3rem 0' }}>
        <p style={{ fontFamily: mono, fontSize: 13, color: '#505068' }}>
          // loading history...
        </p>
      </div>
    );
  }

  return (
    <div>
      {/* Header */}
      <div style={{
        display: 'flex', alignItems: 'center', justifyContent: 'space-between',
        marginBottom: '1.5rem',
      }}>
        <div>
          <h2 style={{ fontFamily: display, fontSize: 18, fontWeight: 600 }}>
            Analysis History
          </h2>
          <p style={{ fontFamily: mono, fontSize: 12, color: '#505068', marginTop: 3 }}>
            // {history.length} past {history.length === 1 ? 'analysis' : 'analyses'}
          </p>
        </div>
        <button onClick={onBack}
          style={{
            fontFamily: mono, fontSize: 12, color: '#505068',
            background: 'none', border: '1px solid #ffffff12',
            borderRadius: 6, padding: '6px 14px', cursor: 'pointer',
            transition: 'all 0.15s',
          }}
          onMouseEnter={e => { e.target.style.color = '#9090a8'; e.target.style.borderColor = '#ffffff20'; }}
          onMouseLeave={e => { e.target.style.color = '#505068'; e.target.style.borderColor = '#ffffff12'; }}
        >
          ← new scan
        </button>
      </div>

      {error && (
        <div style={{
          background: '#ff4d6d12', border: '1px solid #ff4d6d',
          borderRadius: 6, padding: '8px 12px', fontFamily: mono,
          fontSize: 12, color: '#ff4d6d', marginBottom: 12,
        }}>
          // ERR: {error}
        </div>
      )}

      {history.length === 0 ? (
        <div style={{
          textAlign: 'center', padding: '3rem 0',
          border: '1px dashed #ffffff20', borderRadius: 12,
        }}>
          <p style={{ fontFamily: mono, fontSize: 13, color: '#505068' }}>
            // no analyses yet
          </p>
          <p style={{ fontFamily: mono, fontSize: 12, color: '#505068', marginTop: 6 }}>
            Upload a resume to get started
          </p>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
          {history.map((item) => (
            <div key={item.id}
              onClick={() => viewAnalysis(item.id)}
              style={{
                background: '#111118', border: '1px solid #ffffff12',
                borderRadius: 10, padding: '14px 16px', cursor: 'pointer',
                transition: 'all 0.15s',
                display: 'flex', alignItems: 'center', gap: 14,
              }}
              onMouseEnter={e => e.currentTarget.style.borderColor = '#ffffff25'}
              onMouseLeave={e => e.currentTarget.style.borderColor = '#ffffff12'}
            >
              {/* Score circle */}
              <div style={{
                width: 44, height: 44, borderRadius: '50%',
                border: `2px solid ${scoreColor(item.overallScore)}`,
                display: 'flex', alignItems: 'center', justifyContent: 'center',
                fontFamily: mono, fontSize: 14, fontWeight: 700,
                color: scoreColor(item.overallScore), flexShrink: 0,
              }}>
                {item.overallScore}
              </div>

              {/* Info */}
              <div style={{ flex: 1, minWidth: 0 }}>
                <div style={{
                  fontFamily: mono, fontSize: 13, color: '#f0f0f5',
                  whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis',
                }}>
                  {item.fileName}
                </div>
                <div style={{ fontFamily: mono, fontSize: 11, color: '#505068', marginTop: 4 }}>
                  ATS: {item.atsScore}
                  {item.hasJob ? ` · Match: ${item.matchScore}` : ''}
                  {' · '}
                  {new Date(item.analyzedAt).toLocaleDateString()}
                </div>
              </div>

              {/* Arrow */}
              <span style={{ color: '#505068', fontSize: 16 }}>→</span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
