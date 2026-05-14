import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { authApi } from '../../api';

const ROLES = ['EMPLOYEE','MANAGER','CORP_ADMIN','ISSUER_OPS','FINANCE','COMPLIANCE','ADMIN'];

export default function RegisterPage() {
  const navigate = useNavigate();
  const [form, setForm]   = useState({ name:'', email:'', password:'', phone:'', role:'EMPLOYEE' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault(); setError(''); setLoading(true);
    try {
      await authApi.register(form);
      navigate('/login', { state: { registered: true } });
    } catch (err) {
      setError(err.response?.data?.message ?? 'Registration failed.');
    } finally { setLoading(false); }
  };

  const f = (k) => (e) => setForm(p => ({ ...p, [k]: e.target.value }));

  return (
    <div className="cc-login-wrap">
      <div className="cc-login-card" style={{ maxWidth: 460 }}>
        <div className="cc-login-logo">
          <div style={{ width: 48, height: 48, borderRadius: 12, background: 'linear-gradient(135deg,#1a56db,#1140a6)', display: 'flex', alignItems: 'center', justifyContent: 'center', margin: '0 auto 12px', fontWeight: 800, color: '#fff', fontSize: '1.3rem' }}>CC</div>
          <div className="cc-login-title">Create Account</div>
          <div className="cc-login-sub">Join CorpCards Platform</div>
        </div>

        {error && <div className="cc-alert cc-alert-error" style={{ marginBottom: 16 }}><span>⚠️</span> {error}</div>}

        <form onSubmit={handleSubmit}>
          <div className="cc-form-group">
            <label className="cc-label">Full Name</label>
            <input className="cc-input" placeholder="John Smith" value={form.name} onChange={f('name')} required />
          </div>
          <div className="cc-form-group">
            <label className="cc-label">Email</label>
            <input className="cc-input" type="email" placeholder="you@company.com" value={form.email} onChange={f('email')} required />
          </div>
          <div className="cc-form-group">
            <label className="cc-label">Password</label>
            <input className="cc-input" type="password" placeholder="Min 6 characters" value={form.password} onChange={f('password')} required minLength={6} />
          </div>
          <div className="cc-form-group">
            <label className="cc-label">Phone (optional)</label>
            <input className="cc-input" placeholder="555-0100" value={form.phone} onChange={f('phone')} />
          </div>
          <div className="cc-form-group">
            <label className="cc-label">Role</label>
            <select className="cc-select" value={form.role} onChange={f('role')}>
              {ROLES.map(r => <option key={r} value={r}>{r.replace('_',' ')}</option>)}
            </select>
          </div>
          <button type="submit" className="cc-btn cc-btn-primary" style={{ width:'100%', justifyContent:'center', marginTop:8 }} disabled={loading}>
            {loading ? 'Creating…' : 'Create Account'}
          </button>
        </form>
        <div style={{ textAlign:'center', marginTop:18, fontSize:'0.85rem', color:'#6b7280' }}>
          Already have an account? <Link to="/login" style={{ color:'#1a56db', fontWeight:600 }}>Sign in</Link>
        </div>
      </div>
    </div>
  );
}
