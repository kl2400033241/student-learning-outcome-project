import { attainmentApi } from '../../../api';
import AttainmentHeatmap from '../../../components/charts/AttainmentHeatmap';
import OutcomeBarChart from '../../../components/charts/OutcomeBarChart';
import { LevelBadge } from '../../../components/ui/Badges';
import { AsyncView, EmptyState } from '../../../components/ui/Feedback';
import StatCard from '../../../components/ui/StatCard';
import useFetch from '../../../hooks/useFetch';
import { pct, titleCase } from '../../../utils/format';

export default function AttainmentTab({ courseId }) {
  const summary = useFetch(() => attainmentApi.course(courseId), [courseId]);
  const matrix = useFetch(() => attainmentApi.matrix(courseId), [courseId]);

  return (
    <AsyncView loading={summary.loading} error={summary.error} onRetry={summary.reload}>
      {() => {
        const a = summary.data;
        const target = Number(a.targetAttainment);
        if (a.outcomesTotal === 0) {
          return (
            <div className="card">
              <EmptyState title="No learning outcomes yet">Add outcomes, map assessments to them and record scores to see attainment.</EmptyState>
            </div>
          );
        }
        const rows = a.outcomes.map((o) => ({ code: o.code, title: o.title, value: o.classAttainmentPercent }));
        return (
          <div className="stack">
            <div className="grid grid-4">
              <StatCard label="Overall class attainment" value={pct(a.overallAttainmentPercent)} hint="Mean % of students attaining each outcome" />
              <StatCard label="Outcomes met" value={`${a.outcomesMet} / ${a.outcomesTotal}`} hint={`≥ ${target}% of students attained`} />
              <StatCard label="Enrolled students" value={a.enrolledStudents} hint={`${a.totalAssessments} assessments`} />
              <StatCard label="At-risk students" value={a.atRiskStudents} hint="Below threshold or 2+ critical outcomes" />
            </div>

            <div className="card">
              <div className="card-header">
                <div>
                  <h2>% of students attaining each outcome</h2>
                  <p className="muted small">
                    A student attains an outcome by scoring ≥ {Number(a.attainmentThreshold)}% on its mapped assessments. The dashed line is the
                    class target ({target}%).
                  </p>
                </div>
              </div>
              <OutcomeBarChart rows={rows} threshold={target} thresholdLabel="Target" valueLabel="Students attaining" />
              <div className="table-wrap" style={{ marginTop: 12 }}>
                <table className="table">
                  <thead>
                    <tr>
                      <th>Outcome</th>
                      <th>Bloom level</th>
                      <th className="num">Assessments</th>
                      <th className="num">Attained / assessed</th>
                      <th className="num">Class attainment</th>
                      <th className="num">Avg score</th>
                      <th>Level</th>
                    </tr>
                  </thead>
                  <tbody>
                    {a.outcomes.map((o) => (
                      <tr key={o.outcomeId}>
                        <td>
                          <strong>{o.code}</strong> <span className="muted">{o.title}</span>
                        </td>
                        <td>{titleCase(o.bloomLevel)}</td>
                        <td className="num">{o.mappedAssessments || <span title="No assessment measures this outcome">0 ⚠</span>}</td>
                        <td className="num">
                          {o.attainedStudents} / {o.assessedStudents}
                        </td>
                        <td className="num">{pct(o.classAttainmentPercent)}</td>
                        <td className="num">{pct(o.averageScore)}</td>
                        <td>
                          <LevelBadge level={o.level} assessed={o.assessedStudents > 0} />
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
                  <h2>Student × outcome heatmap</h2>
                  <p className="muted small">Each cell is the student’s attainment on that outcome. Click a name for the full report.</p>
                </div>
              </div>
              <AsyncView loading={matrix.loading} error={matrix.error} onRetry={matrix.reload}>
                {() =>
                  matrix.data.rows.length === 0 ? (
                    <EmptyState title="No students enrolled yet" />
                  ) : (
                    <AttainmentHeatmap matrix={matrix.data} courseId={courseId} />
                  )
                }
              </AsyncView>
            </div>
          </div>
        );
      }}
    </AsyncView>
  );
}
