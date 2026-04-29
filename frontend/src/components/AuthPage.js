import React, { useState } from 'react';

const mono = "'JetBrains Mono', monospace";
const display = "'Syne', sans-serif";

export default function AuthPage({ onAuth }) {
  const [isLogin, setIsLogin] = useState(true);
  const [form, setForm] = useState({ fullName: '', email: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    const endpoint = isLogin ? '/api/auth/login' : '/api/auth/signup';
    const body = isLogin
      ? { email: form.email, password: form.password }
      : { fullName: form.fullName, email: form.email, password: form.password };

    try {
      const res = await fetch(endpoint, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
      });
      const data = await res.json();

      if (!res.ok) {
        setError(data.error || 'Authentication failed.');
        setLoading(false);
        return;
      }

      // Save token and user info
      localStorage.setItem('token', data.token);
      localStorage.setItem('userEmail', data.email);
      localStorage.setItem('userName', data.fullName);
      onAuth(data);
    } catch (err) {
      setError('Server unavailable. Make sure the backend is running.');
    }
    setLoading(false);
  };

  const inputStyle = {
    width: '100%', padding: '10px 12px',
    fontFamily: mono, fontSize: 13,
    border: '1px solid #ffffff20', borderRadius: 8,
    background: '#16161f', color: '#f0f0f5',
    outline: 'none', transition: 'border-color 0.2s',
  };

  return (
    <div style={{ maxWidth: 420, margin: '0 auto', padding: '3rem 1rem' }}>
      {/* Header */}
      <div style={{ textAlign: 'center', marginBottom: '2rem' }}>
        <div style={{
          width: 48, height: 48, borderRadius: '50%',
          background: 'linear-gradient(135deg, #00e5a0, #00b37d)',
          display: 'flex', alignItems: 'center', justifyContent: 'center',
          margin: '0 auto 1rem', fontSize: 20,
        }}>⚡</div>
        <h1 style={{ fontFamily: display, fontSize: 22, fontWeight: 600, marginBottom: 6 }}>
          resume<span style={{ color: '#00e5a0' }}>.ai</span>
        </h1>
        <p style={{ fontFamily: mono, fontSize: 12, color: '#505068' }}>
          // AI-powered resume analyzer
        </p>
      </div>

      {/* Tab switcher */}
      <div style={{
        display: 'flex', gap: 0, marginBottom: '1.5rem',
        border: '1px solid #ffffff12', borderRadius: 8, overflow: 'hidden',
      }}>
        {['Login', 'Sign Up'].map((label, i) => {
          const active = (i === 0 && isLogin) || (i === 1 && !isLogin);
          return (
            <button key={label} onClick={() => { setIsLogin(i === 0); setError(''); }}
              style={{
                flex: 1, padding: '10px', border: 'none', fontSize: 13,
                fontFamily: display, fontWeight: 500, cursor: 'pointer',
                background: active ? '#00e5a015' : '#111118',
                color: active ? '#00e5a0' : '#505068',
                borderBottom: active ? '2px solid #00e5a0' : '2px solid transparent',
                transition: 'all 0.2s',
              }}
            >{label}</button>
          );
        })}
      </div>

      {/* Form */}
      <form onSubmit={handleSubmit}>
        {!isLogin && (
          <div style={{ marginBottom: 14 }}>
            <label style={{ fontFamily: mono, fontSize: 11, color: '#505068', display: 'block', marginBottom: 5 }}>
              // FULL_NAME
            </label>
            <input type="text" required value={form.fullName}
              onChange={e => setForm({ ...form, fullName: e.target.value })}
              placeholder="John Doe" style={inputStyle}
              onFocus={e => e.target.style.borderColor = '#00e5a0'}
              onBlur={e => e.target.style.borderColor = '#ffffff20'}
            />
          </div>
        )}

        <div style={{ marginBottom: 14 }}>
          <label style={{ fontFamily: mono, fontSize: 11, color: '#505068', display: 'block', marginBottom: 5 }}>
            // EMAIL
          </label>
          <input type="email" required value={form.email}
            onChange={e => setForm({ ...form, email: e.target.value })}
            placeholder="you@university.edu" style={inputStyle}
            onFocus={e => e.target.style.borderColor = '#00e5a0'}
            onBlur={e => e.target.style.borderColor = '#ffffff20'}
          />
        </div>

        <div style={{ marginBottom: 14 }}>
          <label style={{ fontFamily: mono, fontSize: 11, color: '#505068', display: 'block', marginBottom: 5 }}>
            // PASSWORD
          </label>
          <input type="password" required minLength={6} value={form.password}
            onChange={e => setForm({ ...form, password: e.target.value })}
            placeholder="••••••••" style={inputStyle}
            onFocus={e => e.target.style.borderColor = '#00e5a0'}
            onBlur={e => e.target.style.borderColor = '#ffffff20'}
          />
        </div>

        {/* Error */}
        {error && (
          <div style={{
            background: '#ff4d6d12', border: '1px solid #ff4d6d',
            borderRadius: 6, padding: '8px 12px', fontFamily: mono,
            fontSize: 12, color: '#ff4d6d', marginBottom: 12,
          }}>
            // ERR: {error}
          </div>
        )}

        {/* Submit */}
        <button type="submit" disabled={loading}
          style={{
            width: '100%', padding: 12, border: 'none', borderRadius: 8,
            fontSize: 14, fontWeight: 600, cursor: loading ? 'wait' : 'pointer',
            fontFamily: display, letterSpacing: '0.02em',
            background: loading ? '#00e5a060' : '#00e5a0',
            color: '#000', transition: 'all 0.15s',
          }}
        >
          {loading ? 'Processing...' : isLogin ? 'Log in →' : 'Create account →'}
        </button>
      </form>

      <p style={{
        fontFamily: mono, fontSize: 11, color: '#505068',
        textAlign: 'center', marginTop: '1.5rem',
      }}>
        // capstone project · java + react
      </p>
    </div>
  );
}
