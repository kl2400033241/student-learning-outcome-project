import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { coursesApi } from '../../api';
import { AsyncView, EmptyState } from '../../components/ui/Feedback';
import { useAuth } from '../../context/AuthContext';
import useFetch from '../../hooks/useFetch';
import CourseFormModal from './CourseFormModal';

export default function CoursesPage() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const { data, loading, error, reload } = useFetch(() => coursesApi.list(), []);
  const [creating, setCreating] = useState(false);

  return (
    <>
      <div className="page-header">
        <div>
          <h1>{user.role === 'ADMIN' ? 'All courses' : 'My courses'}</h1>
          <p className="muted">Courses, their learning outcomes, assessments and enrolled students</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={() => setCreating(true)}>
          + New course
        </button>
      </div>

      <AsyncView loading={loading} error={error} onRetry={reload}>
        {() =>
          data.length === 0 ? (
            <div className="card">
              <EmptyState title="No courses yet" action={<button type="button" className="btn btn-primary" onClick={() => setCreating(true)}>Create a course</button>}>
                Start by creating a course and defining its learning outcomes.
              </EmptyState>
            </div>
          ) : (
            <div className="card">
              <div className="table-wrap">
                <table className="table">
                  <thead>
                    <tr>
                      <th>Code</th>
                      <th>Title</th>
                      <th>Semester</th>
                      {user.role === 'ADMIN' && <th>Teacher</th>}
                      <th className="num">Outcomes</th>
                      <th className="num">Assessments</th>
                      <th className="num">Students</th>
                      <th className="num">Threshold</th>
                    </tr>
                  </thead>
                  <tbody>
                    {data.map((c) => (
                      <tr key={c.id}>
                        <td>
                          <Link to={`/courses/${c.id}`}>
                            <strong>{c.code}</strong>
                          </Link>
                        </td>
                        <td>{c.title}</td>
                        <td>{c.semester || '—'}</td>
                        {user.role === 'ADMIN' && <td>{c.teacherName}</td>}
                        <td className="num">{c.outcomeCount}</td>
                        <td className="num">{c.assessmentCount}</td>
                        <td className="num">{c.studentCount}</td>
                        <td className="num">{Number(c.attainmentThreshold)}%</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )
        }
      </AsyncView>

      {creating && (
        <CourseFormModal
          onClose={() => setCreating(false)}
          onSaved={(course) => navigate(`/courses/${course.id}`)}
        />
      )}
    </>
  );
}
