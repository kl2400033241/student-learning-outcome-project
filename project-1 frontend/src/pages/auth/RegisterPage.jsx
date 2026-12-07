import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { errorMessage } from '../../api/client';
import { BrandMark } from '../../components/layout/AppLayout';
import { ErrorBanner } from '../../components/ui/Feedback';
import FormField from '../../components/ui/FormField';
import { homePathFor, useAuth } from '../../context/AuthContext';

export default function RegisterPage() {
  const { user, register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ fullName: '', email: '', password: '', confirm: '' });
  const [error, setError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  if (user) return <Navigate to={homePathFor(user)} replace />;

  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    if (form.password.length < 8) return setError('Password must be at least 8 characters.');
    if (form.password !== form.confirm) return setError('Passwords do not match.');
    setSubmitting(true);
    setError(null);
    try {
      const u = await register({ fullName: form.fullName, email: form.email, password: form.password });
      navigate(homePathFor(u), { replace: true });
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
        <h1 style={{ textAlign: 'center', marginBottom: 4 }}>Create a student account</h1>
        <p className="muted" style={{ textAlign: 'center', marginTop: 0 }}>
          Teachers are added by an administrator.
        </p>
        <ErrorBanner message={error} />
        <form onSubmit={submit} noValidate>
          <FormField label="Full name" autoComplete="name" required value={form.fullName} onChange={set('fullName')} />
          <FormField label="Email" type="email" autoComplete="email" required value={form.email} onChange={set('email')} />
          <FormField label="Password" type="password" autoComplete="new-password" hint="At least 8 characters"
            required value={form.password} onChange={set('password')} />
          <FormField label="Confirm password" type="password" autoComplete="new-password" required
            value={form.confirm} onChange={set('confirm')} />
          <button className="btn btn-primary" style={{ width: '100%' }} disabled={submitting}>
            {submitting ? 'Creating account…' : 'Create account'}
          </button>
        </form>
        <p className="small" style={{ textAlign: 'center' }}>
          Already have an account? <Link to="/login">Sign in</Link>
        </p>
      </div>
    </div>
  );
}
