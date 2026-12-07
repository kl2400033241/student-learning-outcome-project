import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { coursesApi, usersApi } from '../../../api';
import { errorMessage } from '../../../api/client';
import { AsyncView, EmptyState, ErrorBanner } from '../../../components/ui/Feedback';
import Modal from '../../../components/ui/Modal';
import useFetch from '../../../hooks/useFetch';
import { date } from '../../../utils/format';

export default function StudentsTab({ courseId, onChanged }) {
  const { data, loading, error, reload } = useFetch(() => coursesApi.students(courseId), [courseId]);
  const [picking, setPicking] = useState(false);
  const [actionError, setActionError] = useState(null);

  const refresh = () => {
    reload();
    onChanged();
  };

  const remove = async (s) => {
    if (!window.confirm(`Remove ${s.fullName} from this course? Their scores in this course will be deleted.`)) return;
    try {
      await coursesApi.unenroll(courseId, s.studentId);
      refresh();
    } catch (err) {
      setActionError(errorMessage(err));
    }
  };

  return (
    <div className="card">
      <div className="card-header">
        <div>
          <h2>Enrolled students</h2>
          <p className="muted small">{data ? `${data.length} enrolled` : ''}</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={() => setPicking(true)}>
          + Enroll students
        </button>
      </div>
      <ErrorBanner message={actionError} />
      <AsyncView loading={loading} error={error} onRetry={reload}>
        {() =>
          data.length === 0 ? (
            <EmptyState title="No students enrolled">Enroll students to start recording their scores.</EmptyState>
          ) : (
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Enrolled</th>
                    <th />
                  </tr>
                </thead>
                <tbody>
                  {data.map((s) => (
                    <tr key={s.studentId}>
                      <td>
                        <Link to={`/courses/${courseId}/students/${s.studentId}`}>{s.fullName}</Link>
                      </td>
                      <td>{s.email}</td>
                      <td>{date(s.enrolledAt)}</td>
                      <td>
                        <div className="btn-row" style={{ justifyContent: 'flex-end' }}>
                          <Link className="btn btn-sm" to={`/courses/${courseId}/students/${s.studentId}`}>
                            Progress
                          </Link>
                          <button type="button" className="btn btn-sm btn-danger" onClick={() => remove(s)}>
                            Remove
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )
        }
      </AsyncView>
      {picking && (
        <EnrollModal
          courseId={courseId}
          enrolledIds={new Set((data || []).map((s) => s.studentId))}
          onClose={() => setPicking(false)}
          onSaved={() => {
            setPicking(false);
            refresh();
          }}
        />
      )}
    </div>
  );
}

function EnrollModal({ courseId, enrolledIds, onClose, onSaved }) {
  const [q, setQ] = useState('');
  const [results, setResults] = useState([]);
  const [selected, setSelected] = useState(new Set());
  const [error, setError] = useState(null);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    const t = setTimeout(() => {
      usersApi.students(q).then(setResults).catch((e) => setError(errorMessage(e)));
    }, 250);
    return () => clearTimeout(t);
  }, [q]);

  const toggle = (id) => {
    const next = new Set(selected);
    if (next.has(id)) next.delete(id);
    else next.add(id);
    setSelected(next);
  };

  const save = async () => {
    setSaving(true);
    try {
      await coursesApi.enroll(courseId, [...selected]);
      onSaved();
    } catch (e) {
      setError(errorMessage(e));
      setSaving(false);
    }
  };

  const available = results.filter((s) => !enrolledIds.has(s.id));

  return (
    <Modal title="Enroll students" onClose={onClose}>
      <ErrorBanner message={error} />
      <input className="input" placeholder="Search by name or email" value={q} onChange={(e) => setQ(e.target.value)} autoFocus />
      <div className="table-wrap" style={{ maxHeight: 320, overflowY: 'auto', marginTop: 12 }}>
        {available.length === 0 ? (
          <EmptyState title="No matching students">Students can sign up at /register, or an admin can add them.</EmptyState>
        ) : (
          <table className="table">
            <tbody>
              {available.map((s) => (
                <tr key={s.id} onClick={() => toggle(s.id)} style={{ cursor: 'pointer' }}>
                  <td style={{ width: 32 }}>
                    <input type="checkbox" checked={selected.has(s.id)} onChange={() => toggle(s.id)} aria-label={`Select ${s.fullName}`} />
                  </td>
                  <td>{s.fullName}</td>
                  <td className="muted">{s.email}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
      <div className="modal-footer">
        <button type="button" className="btn" onClick={onClose}>
          Cancel
        </button>
        <button type="button" className="btn btn-primary" disabled={saving || selected.size === 0} onClick={save}>
          {saving ? 'Enrolling…' : `Enroll ${selected.size || ''}`}
        </button>
      </div>
    </Modal>
  );
}
