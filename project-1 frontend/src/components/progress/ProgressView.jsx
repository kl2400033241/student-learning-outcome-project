import OutcomeBarChart from '../charts/OutcomeBarChart';
import OutcomeRadarChart from '../charts/OutcomeRadarChart';
import ProgressBar from '../charts/ProgressBar';
import { StatusBadge } from '../ui/Badges';
import { EmptyState } from '../ui/Feedback';
import StatCard from '../ui/StatCard';
import { date, num, pct, titleCase } from '../../utils/format';

/** Full progress breakdown for one student in one course (StudentProgressResponse). */
export default function ProgressView({ progress, viewer = 'student' }) {
  const threshold = Number(progress.attainmentThreshold);
  const self = viewer === 'student';
  const rows = progress.outcomes.map((o) => ({ code: o.code, title: o.title, value: o.attainment, compare: o.classAverage }));
  const anyAssessed = progress.outcomes.some((o) => o.attainment !== null);

  return (
    <div className="stack">
      <div className="grid grid-4">
        <StatCard label="Outcome attainment" value={pct(progress.overallAttainment)} hint={`Threshold ${threshold}%`} />
        <StatCard label="Weighted course score" value={pct(progress.weightedScore)} hint="Graded work so far" />
        <StatCard label="Outcomes attained" value={`${progress.outcomesAttained} / ${progress.outcomesTotal}`}
          hint={progress.atRisk ? '⚠ At risk: needs attention' : 'On track'} />
        <StatCard label="Assessments graded" value={`${progress.gradedAssessments} / ${progress.totalAssessments}`}
          hint={`${pct(progress.completionPercent, 0)} complete`} />
      </div>

      {!anyAssessed ? (
        <div className="card">
          <EmptyState title="No graded work yet">Outcome attainment appears once assessments are graded.</EmptyState>
        </div>
      ) : (
        <div className="grid grid-2">
          <div className="card">
            <div className="card-header">
              <div>
                <h2>Outcome attainment</h2>
                <p className="muted small">{self ? 'You' : 'Student'} compared with the class average</p>
              </div>
            </div>
            <OutcomeBarChart rows={rows} threshold={threshold} valueLabel={self ? 'You' : 'Student'} compareLabel="Class average" />
          </div>
          <div className="card">
            <div className="card-header">
              <div>
                <h2>Outcome profile</h2>
                <p className="muted small">Strengths and gaps across all outcomes</p>
              </div>
            </div>
            <OutcomeRadarChart rows={rows} valueLabel={self ? 'You' : 'Student'} />
          </div>
        </div>
      )}

      <div className="card">
        <div className="card-header">
          <h2>Learning outcomes</h2>
        </div>
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Outcome</th>
                <th>Bloom level</th>
                <th style={{ minWidth: 200 }}>Attainment</th>
                <th className="num">Class avg</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {progress.outcomes.map((o) => (
                <tr key={o.outcomeId}>
                  <td>
                    <strong>{o.code}</strong> <span className="muted">{o.title}</span>
                  </td>
                  <td>{titleCase(o.bloomLevel)}</td>
                  <td>
                    <ProgressBar value={o.attainment} threshold={threshold} label={o.code} />
                  </td>
                  <td className="num">{pct(o.classAverage)}</td>
                  <td>
                    <StatusBadge status={o.status} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <div>
            <h2>Weak areas & recommendations</h2>
            <p className="muted small">Outcomes below the {threshold}% threshold, largest gap first</p>
          </div>
        </div>
        {progress.weakAreas.length === 0 ? (
          <EmptyState title={anyAssessed ? 'No weak areas 🎉' : 'Nothing to show yet'}>
            {anyAssessed ? 'Every assessed outcome is at or above the threshold.' : 'Recommendations appear after grading.'}
          </EmptyState>
        ) : (
          progress.weakAreas.map((w) => (
            <div key={w.outcomeId} className={`weak-item ${w.severity === 'CRITICAL' ? 'critical' : ''}`}>
              <div className="card-header" style={{ marginBottom: 4 }}>
                <div>
                  <strong>{w.outcomeCode}</strong>: {w.outcomeTitle}
                </div>
                <StatusBadge status={w.severity} />
              </div>
              <div className="small muted">
                Attainment {pct(w.attainment)} · {num(w.gap)} points below threshold · {titleCase(w.bloomLevel)} level
                {w.revisitAssessments.length > 0 && <> · Revisit: {w.revisitAssessments.join(', ')}</>}
              </div>
              <ul>
                {w.recommendations.map((r) => (
                  <li key={r}>{r}</li>
                ))}
              </ul>
            </div>
          ))
        )}
      </div>

      <div className="card">
        <div className="card-header">
          <h2>Assessment scores</h2>
        </div>
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Assessment</th>
                <th>Type</th>
                <th>Date</th>
                <th>Outcomes</th>
                <th className="num">Marks</th>
                <th className="num">Score</th>
                <th className="num">Class avg</th>
                <th className="num">Weight</th>
              </tr>
            </thead>
            <tbody>
              {progress.assessments.map((a) => (
                <tr key={a.assessmentId}>
                  <td>
                    {a.title}
                    {a.remarks && <div className="small muted">{a.remarks}</div>}
                  </td>
                  <td>{titleCase(a.type)}</td>
                  <td>{date(a.conductedOn)}</td>
                  <td>{a.outcomeCodes.join(', ') || '—'}</td>
                  <td className="num">{a.marksObtained === null ? <span className="muted">Not graded</span> : `${num(a.marksObtained)} / ${num(a.maxMarks)}`}</td>
                  <td className="num">{pct(a.percentage)}</td>
                  <td className="num">{pct(a.classAverage)}</td>
                  <td className="num">{num(a.weightage)}%</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
