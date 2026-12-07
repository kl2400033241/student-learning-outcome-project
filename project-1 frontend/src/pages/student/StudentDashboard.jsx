import { Link } from 'react-router-dom';
import { attainmentApi } from '../../api';
import ProgressBar from '../../components/charts/ProgressBar';
import { StatusBadge } from '../../components/ui/Badges';
import { AsyncView, EmptyState } from '../../components/ui/Feedback';
import StatCard from '../../components/ui/StatCard';
import { useAuth } from '../../context/AuthContext';
import useFetch from '../../hooks/useFetch';
import { num, pct } from '../../utils/format';

export default function StudentDashboard() {
  const { user } = useAuth();
  const { data, loading, error, reload } = useFetch(() => attainmentApi.myDashboard(), []);

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Hi, {user.fullName.split(' ')[0]}</h1>
          <p className="muted">Your learning outcome progress across all courses</p>
        </div>
      </div>
      <AsyncView loading={loading} error={error} onRetry={reload}>
        {() =>
          data.enrolledCourses === 0 ? (
            <div className="card">
              <EmptyState title="You are not enrolled in any courses yet">
                Your teacher will enroll you; your progress will show up here.
              </EmptyState>
            </div>
          ) : (
            <div className="stack">
              <div className="grid grid-3">
                <StatCard label="Enrolled courses" value={data.enrolledCourses} />
                <StatCard label="Average outcome attainment" value={pct(data.overallAttainment)} />
                <StatCard label="Outcomes attained" value={`${data.outcomesAttained} / ${data.outcomesTotal}`} />
              </div>

              <div className="grid grid-2">
                {data.courses.map((c) => (
                  <div key={c.courseId} className="card course-card">
                    <div>
                      <div className="code">{c.code}</div>
                      <h2>{c.title}</h2>
                      <div className="muted small">{c.teacherName}</div>
                    </div>
                    <div>
                      <div className="kv muted">
                        <span>Outcome attainment</span>
                      </div>
                      <ProgressBar value={c.overallAttainment} label={`${c.code} outcome attainment`} />
                    </div>
                    <div className="kv">
                      <span className="muted">Weighted score</span>
                      <strong>{pct(c.weightedScore)}</strong>
                    </div>
                    <div className="kv">
                      <span className="muted">Outcomes attained</span>
                      <strong>
                        {c.outcomesAttained} / {c.outcomesTotal}
                      </strong>
                    </div>
                    <div className="kv">
                      <span className="muted">Graded so far</span>
                      <strong>{pct(c.completionPercent, 0)}</strong>
                    </div>
                    <div className="btn-row" style={{ justifyContent: 'space-between', alignItems: 'center' }}>
                      {c.weakAreaCount > 0 ? (
                        <StatusBadge status="NEEDS_WORK" />
                      ) : (
                        <StatusBadge status={c.overallAttainment === null ? 'NOT_ASSESSED' : 'ATTAINED'} />
                      )}
                      <Link className="btn btn-sm" to={`/my-courses/${c.courseId}`}>
                        View progress →
                      </Link>
                    </div>
                  </div>
                ))}
              </div>

              <div className="card">
                <div className="card-header">
                  <div>
                    <h2>Top areas to improve</h2>
                    <p className="muted small">Your weakest outcomes across all courses</p>
                  </div>
                </div>
                {data.topWeakAreas.length === 0 ? (
                  <EmptyState title="No weak areas right now">Keep it up!</EmptyState>
                ) : (
                  data.topWeakAreas.map((w) => (
                    <div key={`${w.courseId}-${w.outcomeId}`} className={`weak-item ${w.severity === 'CRITICAL' ? 'critical' : ''}`}>
                      <div className="card-header" style={{ marginBottom: 4 }}>
                        <div>
                          <span className="muted">{w.courseCode}</span> · <strong>{w.outcomeCode}</strong>: {w.outcomeTitle}
                        </div>
                        <StatusBadge status={w.severity} />
                      </div>
                      <div className="small muted">
                        {pct(w.attainment)} attained · {num(w.gap)} points below threshold
                      </div>
                      <ul>
                        <li>{w.recommendations[0]}</li>
                      </ul>
                      <Link className="small" to={`/my-courses/${w.courseId}`}>
                        See all recommendations →
                      </Link>
                    </div>
                  ))
                )}
              </div>
            </div>
          )
        }
      </AsyncView>
    </>
  );
}
