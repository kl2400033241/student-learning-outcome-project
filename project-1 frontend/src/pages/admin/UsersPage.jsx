import { useEffect, useState } from 'react';
import { usersApi } from '../../api';
import { errorMessage } from '../../api/client';
import { RoleBadge } from '../../components/ui/Badges';
import { AsyncView, EmptyState, ErrorBanner } from '../../components/ui/Feedback';
import FormField from '../../components/ui/FormField';
import Modal from '../../components/ui/Modal';
import { useAuth } from '../../context/AuthContext';
import useFetch from '../../hooks/useFetch';
import { ROLES, date, titleCase } from '../../utils/format';

export default function UsersPage() {
  const { user: me } = useAuth();
  const [role, setRole] = useState('');
  const [q, setQ] = useState('');
  const [query, setQuery] = useState('');
  const [page, setPage] = useState(0);
  const [editing, setEditing] = useState(null);
  const [actionError, setActionError] = useState(null);

  // Debounce the search box
  useEffect(() => {
    const t = setTimeout(() => {
      setQuery(q);
      setPage(0);
    }, 300);
    return () => clearTimeout(t);
  }, [q]);

  const { data, loading, error, reload } = useFetch(
    () => usersApi.search({ role: role || undefined, q: query || undefined, page, size: 15 }),
    [role, query, page],
  );

  const act = async (fn) => {
    setActionError(null);
    try {
      await fn();
      reload();
    } catch (err) {
      setActionError(errorMessage(err));
    }
  };

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Users</h1>
          <p className="muted">Manage teachers, students and administrators</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={() => setEditing({})}>
          + New user
        </button>
      </div>

      <div className="card">
        <div className="btn-row" style={{ marginBottom: 16 }}>
          <input className="input" style={{ maxWidth: 320 }} placeholder="Search name or email" value={q} onChange={(e) => setQ(e.target.value)} />
          <select className="input" style={{ maxWidth: 180 }} value={role} onChange={(e) => { setRole(e.target.value); setPage(0); }} aria-label="Filter by role">
            <option value="">All roles</option>
            {ROLES.map((r) => (
              <option key={r} value={r}>
                {titleCase(r)}
              </option>
            ))}
          </select>
        </div>
        <ErrorBanner message={actionError} />
        <AsyncView loading={loading} error={error} onRetry={reload}>
          {() =>
            data.content.length === 0 ? (
              <EmptyState title="No users match your filters" />
            ) : (
              <>
                <div className="table-wrap">
                  <table className="table">
                    <thead>
                      <tr>
                        <th>Name</th>
                        <th>Email</th>
                        <th>Role</th>
                        <th>Status</th>
                        <th>Joined</th>
                        <th />
                      </tr>
                    </thead>
                    <tbody>
                      {data.content.map((u) => (
                        <tr key={u.id}>
                          <td>
                            <strong>{u.fullName}</strong>
                            {u.id === me.id && <span className="muted small"> (you)</span>}
                          </td>
                          <td>{u.email}</td>
                          <td>
                            <RoleBadge role={u.role} />
                          </td>
                          <td>{u.active ? 'Active' : <span className="muted">Deactivated</span>}</td>
                          <td>{date(u.createdAt)}</td>
                          <td>
                            <div className="btn-row" style={{ justifyContent: 'flex-end' }}>
                              <button type="button" className="btn btn-sm" onClick={() => setEditing(u)}>
                                Edit
                              </button>
                              {u.id !== me.id && (
                                <>
                                  <button type="button" className="btn btn-sm" onClick={() => act(() => usersApi.setActive(u.id, !u.active))}>
                                    {u.active ? 'Deactivate' : 'Activate'}
                                  </button>
                                  <button type="button" className="btn btn-sm btn-danger"
                                    onClick={() => window.confirm(`Delete ${u.fullName}? This also removes their enrollments and scores.`) && act(() => usersApi.remove(u.id))}>
                                    Delete
                                  </button>
                                </>
                              )}
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
                {data.totalPages > 1 && (
                  <div className="btn-row" style={{ justifyContent: 'space-between', alignItems: 'center', marginTop: 12 }}>
                    <span className="muted small">
                      Page {data.page + 1} of {data.totalPages} · {data.totalElements} users
                    </span>
                    <div className="btn-row">
                      <button type="button" className="btn btn-sm" disabled={page === 0} onClick={() => setPage(page - 1)}>
                        ← Previous
                      </button>
                      <button type="button" className="btn btn-sm" disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>
                        Next →
                      </button>
                    </div>
                  </div>
                )}
              </>
            )
          }
        </AsyncView>
      </div>

      {editing && (
        <UserModal
          user={editing.id ? editing : null}
          isSelf={editing.id === me.id}
          onClose={() => setEditing(null)}
          onSaved={() => {
            setEditing(null);
            reload();
          }}
        />
      )}
    </>
  );
}

function UserModal({ user, isSelf, onClose, onSaved }) {
  const [form, setForm] = useState(
    user ? { fullName: user.fullName, email: user.email, role: user.role, password: '' } : { fullName: '', email: '', role: 'TEACHER', password: '' },
  );
  const [error, setError] = useState(null);
  const [saving, setSaving] = useState(false);
  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      if (user) await usersApi.update(user.id, { ...form, password: form.password || null });
      else await usersApi.create(form);
      onSaved();
    } catch (err) {
      setError(errorMessage(err));
      setSaving(false);
    }
  };

  return (
    <Modal title={user ? `Edit ${user.fullName}` : 'New user'} onClose={onClose}>
      <ErrorBanner message={error} />
      <form onSubmit={submit}>
        <FormField label="Full name" required maxLength={120} value={form.fullName} onChange={set('fullName')} />
        <FormField label="Email" type="email" required maxLength={160} value={form.email} onChange={set('email')} />
        <div className="form-row">
          <FormField label="Role" as="select" value={form.role} onChange={set('role')} disabled={isSelf}>
            {ROLES.map((r) => (
              <option key={r} value={r}>
                {titleCase(r)}
              </option>
            ))}
          </FormField>
          <FormField label={user ? 'New password' : 'Password'} type="password" autoComplete="new-password" required={!user}
            minLength={8} hint={user ? 'Leave blank to keep the current one' : 'At least 8 characters'} value={form.password} onChange={set('password')} />
        </div>
        <div className="modal-footer">
          <button type="button" className="btn" onClick={onClose}>
            Cancel
          </button>
          <button className="btn btn-primary" disabled={saving}>
            {saving ? 'Saving…' : 'Save user'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
