import { useState } from 'react';
import { Link } from 'react-router-dom';
import { coursesApi, reportsApi } from '../../../api';
import { errorMessage } from '../../../api/client';
import { AsyncView, EmptyState, ErrorBanner } from '../../../components/ui/Feedback';
import useFetch from '../../../hooks/useFetch';

export default function ReportsTab({ courseId, course }) {
  const { data, loading, error, reload } = useFetch(() => coursesApi.students(courseId), [courseId]);
  const [downloadError, setDownloadError] = useState(null);
  const [busy, setBusy] = useState(null);

  const run = async (id, fn) => {
    setBusy(id);
    setDownloadError(null);
    try {
      await fn();
    } catch (err) {
      setDownloadError(errorMessage(err));
    } finally {
      setBusy(null);
    }
  };

  return (
    <div className="stack">
      <ErrorBanner message={downloadError} />
      <div className="card">
        <div className="card-header">
          <div>
            <h2>Outcome attainment report</h2>
            <p className="muted small">
              Course summary plus, for every outcome, students assessed and attaining, class attainment %, average score and level (CSV, opens in Excel).
            </p>
          </div>
          <button type="button" className="btn btn-primary" disabled={busy === 'course'}
            onClick={() => run('course', () => reportsApi.outcomes(courseId))}>
            {busy === 'course' ? 'Preparing…' : `Download ${course.code} report`}
          </button>
        </div>
      </div>
      <div className="card">
        <div className="card-header">
          <div>
            <h2>Student progress reports</h2>
            <p className="muted small">Per-student outcome attainment, scores, weak areas and recommendations.</p>
          </div>
        </div>
        <AsyncView loading={loading} error={error} onRetry={reload}>
          {() =>
            data.length === 0 ? (
              <EmptyState title="No students enrolled" />
            ) : (
              <div className="table-wrap">
                <table className="table">
                  <tbody>
                    {data.map((s) => (
                      <tr key={s.studentId}>
                        <td>{s.fullName}</td>
                        <td className="muted">{s.email}</td>
                        <td>
                          <div className="btn-row" style={{ justifyContent: 'flex-end' }}>
                            <Link className="btn btn-sm" to={`/courses/${courseId}/students/${s.studentId}`}>
                              View
                            </Link>
                            <button type="button" className="btn btn-sm" disabled={busy === s.studentId}
                              onClick={() => run(s.studentId, () => reportsApi.student(courseId, s.studentId))}>
                              {busy === s.studentId ? 'Preparing…' : 'CSV'}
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
      </div>
    </div>
  );
}
