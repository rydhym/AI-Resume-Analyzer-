import React, { useEffect, useRef } from 'react';

const mono = "'JetBrains Mono', monospace";
const display = "'Syne', sans-serif";

function scoreClass(n) { return n >= 70 ? 'good' : n >= 45 ? 'mid' : 'low'; }
function scoreLabel(n) { return n >= 70 ? 'STRONG' : n >= 45 ? 'FAIR' : 'WEAK'; }
const colors = { good: '#00e5a0', mid: '#f5a623', low: '#ff4d6d' };
const bgColors = { good: '#00e5a010', mid: '#f5a62312', low: '#ff4d6d12' };

// ── Score tile ───────────────────────────────────────────
function ScoreTile({ label, value, na }) {
  const cls = na ? null : scoreClass(value);
  const color = na ? '#505068' : colors[cls];
  return (
    <div style={{
      background: '#111118', border: '1px solid #ffffff12',
      borderRadius: 10, padding: '14px 12px', textAlign: 'center',
      position: 'relative', overflow: 'hidden',
    }}>
      <div style={{
        position: 'absolute', top: 0, left: 0, right: 0, height: 2,
        background: na ? 'transparent' : color, borderRadius: '2px 2px 0 0',
      }} />
      <div style={{ fontFamily: mono, fontSize: 10, color: '#505068', letterSpacing: '0.08em', marginBottom: 8, textTransform: 'uppercase' }}>
        {label}
      </div>
      <div style={{ fontSize: na ? 18 : 30, fontWeight: 700, fontFamily: mono, color, lineHeight: 1 }}>
        {na ? 'N/A' : Math.round(value)}
      </div>
      <div style={{ fontFamily: mono, fontSize: 10, marginTop: 6, color }}>
        {na ? 'no JD provided' : scoreLabel(value)}
      </div>
    </div>
  );
}

// ── Section bar ──────────────────────────────────────────
function SectionBar({ label, value }) {
  const barRef = useRef();
  const cls = scoreClass(value);
  useEffect(() => {
    setTimeout(() => {
      if (barRef.current) barRef.current.style.width = Math.round(value) + '%';
    }, 150);
  }, [value]);
  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 12, fontFamily: mono, marginBottom: 6 }}>
        <span style={{ color: '#9090a8', textTransform: 'capitalize' }}>{label}</span>
        <span style={{ color: '#505068' }}>{Math.round(value)}/100</span>
      </div>
      <div style={{ height: 4, background: '#1c1c28', borderRadius: 2, overflow: 'hidden' }}>
        <div ref={barRef} style={{
          height: '100%', width: '0%', borderRadius: 2,
          background: colors[cls], transition: 'width 1.2s cubic-bezier(0.4,0,0.2,1)',
        }} />
      </div>
    </div>
  );
}

// ── Card wrapper ─────────────────────────────────────────
function Card({ title, badge, children }) {
  return (
    <div style={{
      background: '#111118', border: '1px solid #ffffff12',
      borderRadius: 10, padding: '1.25rem', marginBottom: '1rem',
    }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 14 }}>
        <div style={{ width: 6, height: 6, borderRadius: '50%', background: '#00e5a0', flexShrink: 0 }} />
        <h3 style={{ fontFamily: display, fontSize: 13, fontWeight: 600, letterSpacing: '0.04em', textTransform: 'uppercase', color: '#9090a8' }}>
          {title}
        </h3>
        {badge && <span style={{ fontFamily: mono, fontSize: 10, color: '#505068', marginLeft: 'auto' }}>{badge}</span>}
      </div>
      {children}
    </div>
  );
}

// ── Main Results Panel ───────────────────────────────────
export default function ResultsPanel({ data, onReset, onHistory }) {
  const suggBadges = { tip: 'TIP', warn: 'WARN', miss: 'GAP' };
  const suggColors = { tip: '#00e5a0', warn: '#f5a623', miss: '#ff4d6d' };

  return (
    <div>
      {/* Top row */}
      <div style={{ display: 'flex', alignItems: 'flex-start', justifyContent: 'space-between', marginBottom: '1.5rem' }}>
        <div>
          <h2 style={{ fontFamily: display, fontSize: 18, fontWeight: 600 }}>
            {data.candidateName || 'Analysis complete'}
          </h2>
          <p style={{ fontFamily: mono, fontSize: 12, color: '#505068', marginTop: 3 }}>
            // analyzed · {new Date().toLocaleTimeString()}
          </p>
        </div>
        <button
          onClick={onReset}
          style={{
            fontFamily: mono, fontSize: 12, color: '#505068',
            background: 'none', border: '1px solid #ffffff12',
            borderRadius: 6, padding: '6px 14px', transition: 'all 0.15s',
          }}
          onMouseEnter={e => { e.target.style.color = '#9090a8'; e.target.style.borderColor = '#ffffff20'; }}
          onMouseLeave={e => { e.target.style.color = '#505068'; e.target.style.borderColor = '#ffffff12'; }}
        >
          ↺ new scan
        </button>
      </div>

      {/* Score tiles */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 10, marginBottom: '1.25rem' }}>
        <ScoreTile label="Overall" value={data.overallScore} />
        <ScoreTile label="ATS Score" value={data.atsScore} />
        {data.hasJob
          ? <ScoreTile label="Job Match" value={data.matchScore} />
          : <ScoreTile label="Job Match" na />}
      </div>

      {/* Summary */}
      <Card title="Candidate profile">
        <p style={{ fontFamily: mono, fontSize: 13, color: '#9090a8', lineHeight: 1.8 }}>
          {data.summary}
        </p>
      </Card>

      {/* Section breakdown */}
      <Card title="Section breakdown" badge={`${Math.round(Object.values(data.sections).reduce((a,b)=>a+b,0)/4)} avg`}>
        <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          {Object.entries(data.sections).map(([key, val]) => (
            <SectionBar key={key} label={key} value={val} />
          ))}
        </div>
      </Card>

      {/* Skills */}
      <Card title="Skills analysis" badge={`${(data.detectedSkills||[]).length} found · ${(data.missingSkills||[]).length} missing`}>
        <p style={{ fontFamily: mono, fontSize: 10, color: '#505068', letterSpacing: '0.06em', textTransform: 'uppercase', marginBottom: 8 }}>
          // detected in resume
        </p>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 7 }}>
          {(data.detectedSkills || []).map(skill => (
            <span key={skill} style={{
              fontFamily: mono, fontSize: 11, padding: '4px 10px', borderRadius: 4,
              background: '#00e5a010', border: '1px solid #00b37d', color: '#00e5a0',
            }}>{skill}</span>
          ))}
          {(!data.detectedSkills || data.detectedSkills.length === 0) && (
            <span style={{ fontFamily: mono, fontSize: 12, color: '#505068' }}>none detected</span>
          )}
        </div>

        {data.missingSkills && data.missingSkills.length > 0 && (
          <>
            <p style={{ fontFamily: mono, fontSize: 10, color: '#505068', letterSpacing: '0.06em', textTransform: 'uppercase', margin: '14px 0 8px' }}>
              // potentially missing
            </p>
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 7 }}>
              {data.missingSkills.map(skill => (
                <span key={skill} style={{
                  fontFamily: mono, fontSize: 11, padding: '4px 10px', borderRadius: 4,
                  background: '#16161f', border: '1px solid #ffffff20', color: '#505068',
                }}>{skill}</span>
              ))}
            </div>
          </>
        )}
      </Card>

      {/* Suggestions */}
      <Card title="Suggestions" badge={`${(data.suggestions||[]).length} items`}>
        <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
          {(data.suggestions || []).map((s, i) => (
            <div key={i} style={{
              display: 'flex', gap: 10, padding: '10px 12px', borderRadius: 0,
              borderLeft: `2px solid ${suggColors[s.type] || '#505068'}`,
              background: bgColors[scoreClass(s.type === 'tip' ? 80 : s.type === 'warn' ? 50 : 20)] || '#16161f',
            }}>
              <span style={{
                fontFamily: mono, fontSize: 10, fontWeight: 500,
                padding: '2px 6px', borderRadius: 3, whiteSpace: 'nowrap',
                height: 'fit-content', marginTop: 1,
                background: `${suggColors[s.type]}20`,
                color: suggColors[s.type],
              }}>
                {suggBadges[s.type] || '·'}
              </span>
              <span style={{ fontFamily: mono, fontSize: 12, color: '#9090a8', lineHeight: 1.6 }}>
                {s.text}
              </span>
            </div>
          ))}
        </div>
      </Card>

      {/* Footer */}
      <div style={{ display: 'flex', gap: 10, marginTop: '0.5rem' }}>
        <button
          onClick={onReset}
          style={{
            fontFamily: mono, fontSize: 12, color: '#505068',
            background: 'none', border: '1px solid #ffffff12',
            borderRadius: 6, padding: '7px 14px',
            transition: 'all 0.15s', cursor: 'pointer',
          }}
          onMouseEnter={e => { e.target.style.color = '#9090a8'; e.target.style.borderColor = '#ffffff20'; }}
          onMouseLeave={e => { e.target.style.color = '#505068'; e.target.style.borderColor = '#ffffff12'; }}
        >
          ↺ analyze another resume
        </button>
        {onHistory && (
          <button
            onClick={onHistory}
            style={{
              fontFamily: mono, fontSize: 12, color: '#505068',
              background: 'none', border: '1px solid #ffffff12',
              borderRadius: 6, padding: '7px 14px',
              transition: 'all 0.15s', cursor: 'pointer',
            }}
            onMouseEnter={e => { e.target.style.color = '#00e5a0'; e.target.style.borderColor = '#ffffff20'; }}
            onMouseLeave={e => { e.target.style.color = '#505068'; e.target.style.borderColor = '#ffffff12'; }}
          >
            ◷ view history
          </button>
        )}
      </div>
    </div>
  );
}
