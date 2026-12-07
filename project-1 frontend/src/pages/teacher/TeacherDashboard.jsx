import { Link } from 'react-router-dom';
import { attainmentApi } from '../../api';
import ProgressBar from '../../components/charts/ProgressBar';
import { AsyncView, EmptyState } from '../../components/ui/Feedback';
import StatCard from '../../components/ui/StatCard';
import { useAuth } from '../../context/AuthContext';
import useFetch from '../../hooks/useFetch';
import { pct } from '../../utils/format';

export default function TeacherDashboard() {
  const { user } = useAuth();
  const { data, loading, error, reload } = useFetch(() => attainmentApi.teacherDashboard(), []);

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Dashboard</h1>
          <p className="muted">{user.role === 'ADMIN' ? 'Outcome attainment across all courses' : 'Outcome attainment across your courses'}</p>
        </div>
        <Link className="btn btn-primary" to="/courses">
          Manage courses
        </Link>
      </div>
      <AsyncView loading={loading} error={error} onRetry={reload}>
        {() =>
          data.totalCourses === 0 ? (
            <div className="card">
              <EmptyState title="No courses yet" action={<Link className="btn btn-primary" to="/courses">Create your first course</Link>}>
                Create a course, define its learning outcomes and start recording assessments.
              </EmptyState>
            </div>
          ) : (
            <div className="stack">
              <div className="grid grid-4">
                <StatCard label="Courses" value={data.totalCourses} hint={`${data.totalAssessments} assessments`} />
                <StatCard label="Students" value={data.totalStudents} hint="Distinct enrolled students" />
                <StatCard label="Outcomes met" value={pct(data.outcomesMetPercent)} hint="Reached level 3 (target)" />
                <StatCard label="At-risk enrollments" value={data.atRiskStudents} hint="Below threshold or 2+ critical outcomes" />
              </div>

              <div className="card">
                <div className="card-header">
                  <h2>Courses</h2>
                </div>
                <div className="table-wrap">
                  <table className="table">
                    <thead>
                      <tr>
                        <th>Course</th>
                        <th className="num">Students</th>
                        <th style={{ minWidth: 200 }}>Class attainment</th>
                        <th className="num">Outcomes met</th>
                        <th className="num">At risk</th>
                      </tr>
                    </thead>
                    <tbody>
                      {data.courses.map((c) => (
                        <tr key={c.courseId}>
                          <td>
                            <Link to={`/courses/${c.courseId}`}>
                              <strong>{c.code}</strong>
                            </Link>{' '}
                            <span className="muted">{c.title}</span>
                          </td>
                          <td className="num">{c.students}</td>
                          <td>
                            <ProgressBar value={c.overallAttainment} label={`${c.code} class attainment`} />
                          </td>
                          <td className="num">
                            {c.outcomesMet} / {c.outcomesTotal}
                          </td>
                          <td className="num">{c.atRiskStudents}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>

              <div className="card">
                <div className="card-header">
                  <div>
                    <h2>Outcomes needing attention</h2>
                    <p className="muted small">Lowest class attainment among outcomes that have not met their target</p>
                  </div>
                </div>
                {data.weakestOutcomes.length === 0 ? (
                  <EmptyState title="Every assessed outcome is meeting its target" />
                ) : (
                  <div className="table-wrap">
                    <table className="table">
                      <thead>
                        <tr>
                          <th>Course</th>
                          <th>Outcome</th>
                          <th style={{ minWidth: 200 }}>% of students attaining</th>
                        </tr>
                      </thead>
                      <tbody>
                        {data.weakestOutcomes.map((o) => (
                          <tr key={`${o.courseId}-${o.outcomeId}`}>
                            <td>
                              <Link to={`/courses/${o.courseId}`}>{o.courseCode}</Link>
                            </td>
                            <td>
                              <strong>{o.outcomeCode}</strong> <span className="muted">{o.outcomeTitle}</span>
                            </td>
                            <td>
                              <ProgressBar value={o.classAttainmentPercent} label={o.outcomeCode} />
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            </div>
          )
        }
      </AsyncView>
    </>
  );
}
