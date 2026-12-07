import { useState } from 'react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import { errorMessage } from '../../api/client';
import { BrandMark } from '../../components/layout/AppLayout';
import { ErrorBanner } from '../../components/ui/Feedback';
import FormField from '../../components/ui/FormField';
import { homePathFor, useAuth } from '../../context/AuthContext';

const DEMO = [
  { label: 'Teacher', email: 'teacher@outcometrack.dev', password: 'Teacher@123' },
  { label: 'Student', email: 'student6@outcometrack.dev', password: 'Student@123' },
  { label: 'Admin', email: 'admin@outcometrack.dev', password: 'Admin@123' },
];

export default function LoginPage() {
  const { user, login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [form, setForm] = useState({ email: '', password: '' });
  const [error, setError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  if (user) return <Navigate to={homePathFor(user)} replace />;

  const submit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError(null);
    try {
      const u = await login(form.email, form.password);
      navigate(location.state?.from || homePathFor(u), { replace: true });
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="card auth-card">
        <div className="brand">
          <BrandMark /> OutcomeTrack
        </div>
        <h1 style={{ textAlign: 'center', marginBottom: 4 }}>Welcome back</h1>
        <p className="muted" style={{ textAlign: 'center', marginTop: 0 }}>
          Sign in to track learning outcomes
        </p>
        <ErrorBanner message={error} />
        <form onSubmit={submit} noValidate>
          <FormField label="Email" type="email" autoComplete="email" required value={form.email}
            onChange={(e) => setForm({ ...form, email: e.target.value })} />
          <FormField label="Password" type="password" autoComplete="current-password" required value={form.password}
            onChange={(e) => setForm({ ...form, password: e.target.value })} />
          <button className="btn btn-primary" style={{ width: '100%' }} disabled={submitting}>
            {submitting ? 'Signing in…' : 'Sign in'}
          </button>
        </form>
        <p className="small" style={{ textAlign: 'center' }}>
          New student? <Link to="/register">Create an account</Link>
        </p>
        <div className="demo-accounts">
          Demo accounts (seed data):{' '}
          {DEMO.map((d) => (
            <button key={d.label} type="button" className="btn btn-sm" style={{ margin: '4px 4px 0 0' }}
              onClick={() => setForm({ email: d.email, password: d.password })}>
              {d.label}
            </button>
          ))}
        </div>
      </div>
    </div>
  );
}
