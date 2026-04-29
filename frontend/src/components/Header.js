import React from 'react';

const styles = {
  header: {
    display: 'flex', alignItems: 'center', justifyContent: 'space-between',
    marginBottom: '1.75rem', paddingBottom: '1rem',
    borderBottom: '1px solid #ffffff12',
  },
  brand: { display: 'flex', alignItems: 'center', gap: 10 },
  dot: {
    width: 8, height: 8, background: '#00e5a0', borderRadius: '50%',
    animation: 'pulse 2s ease-in-out infinite',
  },
  brandName: { fontSize: 15, fontWeight: 600, letterSpacing: '0.02em' },
  accent: { color: '#00e5a0' },
  tag: {
    fontFamily: "'JetBrains Mono', monospace", fontSize: 10,
    color: '#505068', border: '1px solid #ffffff20',
    padding: '2px 8px', borderRadius: 3,
  },
};

export default function Header() {
  return (
    <>
      <style>{`@keyframes pulse{0%,100%{opacity:1;transform:scale(1)}50%{opacity:0.5;transform:scale(0.8)}}`}</style>
      <div style={styles.header}>
        <div style={styles.brand}>
          <div style={styles.dot} />
          <span style={styles.brandName}>
            resume<span style={styles.accent}>.ai</span>
          </span>
        </div>
        <span style={styles.tag}>v2.0 · java ai engine</span>
      </div>
    </>
  );
}
