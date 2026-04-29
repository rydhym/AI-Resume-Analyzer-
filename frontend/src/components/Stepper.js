import React from 'react';

const STEPS = ['Upload', 'Analyze', 'Results'];

export default function Stepper({ currentStep }) {
  return (
    <div style={{ display: 'flex', alignItems: 'center', marginBottom: '2rem' }}>
      {STEPS.map((label, i) => {
        const num = i + 1;
        const done = currentStep > num;
        const active = currentStep === num;
        return (
          <React.Fragment key={num}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <div style={{
                width: 28, height: 28, borderRadius: '50%', display: 'flex',
                alignItems: 'center', justifyContent: 'center',
                fontFamily: "'JetBrains Mono', monospace", fontSize: 11,
                flexShrink: 0, transition: 'all 0.3s',
                border: done ? 'none' : active ? '1px solid #00e5a0' : '1px solid #ffffff20',
                background: done ? '#00b37d' : active ? '#00e5a010' : 'transparent',
                color: done ? '#000' : active ? '#00e5a0' : '#505068',
              }}>
                {done ? '✓' : `0${num}`}
              </div>
              <span style={{
                fontSize: 11, whiteSpace: 'nowrap', transition: 'color 0.3s',
                color: done ? '#00b37d' : active ? '#9090a8' : '#505068',
              }}>{label}</span>
            </div>
            {i < STEPS.length - 1 && (
              <div style={{
                flex: 1, height: 1, margin: '0 10px', transition: 'background 0.3s',
                background: currentStep > num + 1 || done ? '#00b37d' : '#ffffff12',
              }} />
            )}
          </React.Fragment>
        );
      })}
    </div>
  );
}
