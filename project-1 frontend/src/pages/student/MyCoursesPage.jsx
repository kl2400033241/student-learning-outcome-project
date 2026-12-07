import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { coursesApi, outcomesApi } from '../../api';
import { AsyncView, EmptyState } from '../../components/ui/Feedback';
import useFetch from '../../hooks/useFetch';
import { titleCase } from '../../utils/format';

export default function MyCoursesPage() {
  const { data: courses, loading, error, reload } = useFetch(() => coursesApi.list(), []);
  const [outcomes, setOutcomes] = useState({});

  useEffect(() => {
    if (!courses) return;
    Promise.all(courses.map((c) => outcomesApi.list(c.id).then((list) => [c.id, list])))
      .then((pairs) => setOutcomes(Object.fromEntries(pairs)))
      .catch(() => setOutcomes({}));
  }, [courses]);

  return (
    <>
      <div className="page-header">
        <div>
          <h1>My courses</h1>
          <p className="muted">Courses you are enrolled in and the outcomes each one measures</p>
        </div>
      </div>
      <AsyncView loading={loading} error={error} onRetry={reload}>
        {() =>
          courses.length === 0 ? (
            <div className="card">
              <EmptyState title="No courses yet">You will see courses here once a teacher enrolls you.</EmptyState>
            </div>
          ) : (
            courses.map((c) => (
              <div key={c.id} className="card">
                <div className="card-header">
                  <div>
                    <div className="code small" style={{ color: 'var(--primary)', fontWeight: 700 }}>
                      {c.code} {c.semester && <span className="muted">· {c.semester}</span>}
                    </div>
                    <h2>{c.title}</h2>
                    <p className="muted small">
                      {c.teacherName} · {c.assessmentCount} assessments · pass threshold {Number(c.attainmentThreshold)}%
                    </p>
                  </div>
                  <Link className="btn btn-primary" to={`/my-courses/${c.id}`}>
                    View my progress
                  </Link>
                </div>
                {c.description && <p style={{ marginTop: 0 }}>{c.description}</p>}
                <div className="table-wrap">
                  <table className="table">
                    <thead>
                      <tr>
                        <th>Outcome</th>
                        <th>Description</th>
                        <th>Bloom level</th>
                      </tr>
                    </thead>
                    <tbody>
                      {(outcomes[c.id] || []).map((o) => (
                        <tr key={o.id}>
                          <td>
                            <strong>{o.code}</strong>
                          </td>
                          <td>{o.title}</td>
                          <td>{titleCase(o.bloomLevel)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            ))
          )
        }
      </AsyncView>
    </>
  );
}
