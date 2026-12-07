import { Link } from 'react-router-dom';
import { inkOn, rampColor, useChartTheme } from '../../utils/chartTheme';
import { STATUS, statusFor } from '../../utils/attainment';
import { pct } from '../../utils/format';

/**
 * Student × outcome grid. Cell color = attainment on a single-hue sequential ramp; cells below the
 * threshold get a red ring plus a ▼ marker so the state never relies on color alone.
 */
export default function AttainmentHeatmap({ matrix, courseId }) {
  const theme = useChartTheme();
  const threshold = Number(matrix.attainmentThreshold);

  return (
    <div>
      <div className="table-wrap">
        <table className="heatmap">
          <thead>
            <tr>
              <th className="row-head">Student</th>
              {matrix.outcomes.map((o) => (
                <th key={o.outcomeId} title={o.title}>
                  {o.code}
                </th>
              ))}
              <th>Overall</th>
            </tr>
          </thead>
          <tbody>
            {matrix.rows.map((row) => (
              <tr key={row.studentId}>
                <th className="row-head">
                  <Link to={`/courses/${courseId}/students/${row.studentId}`}>{row.studentName}</Link>
                  {row.atRisk && <span className="badge tone-critical" style={{ marginLeft: 8 }}><span className="badge-dot">!</span>At risk</span>}
                </th>
                {matrix.outcomes.map((o) => (
                  <Cell key={o.outcomeId} value={row.attainment[o.outcomeId]} threshold={threshold} theme={theme}
                    title={`${row.studentName} · ${o.code}: ${o.title}`} />
                ))}
                <Cell value={row.overall} threshold={threshold} theme={theme} title={`${row.studentName} · overall`} />
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <div className="legend" style={{ marginTop: 12 }}>
        <span>
          0%{' '}
          <span className="ramp" aria-hidden="true">
            {theme.ramp.map((c) => (
              <span key={c} style={{ background: c }} />
            ))}
          </span>{' '}
          100%
        </span>
        <span>
          <span className="legend-swatch" style={{ boxShadow: `inset 0 0 0 2px ${theme.critical}` }} />▼ below {threshold}% threshold
        </span>
        <span>– not assessed yet</span>
      </div>
    </div>
  );
}

function Cell({ value, threshold, theme, title }) {
  if (value === null || value === undefined) {
    return (
      <td className="na" title={`${title}: not assessed`}>
        –
      </td>
    );
  }
  const below = value < threshold;
  const status = STATUS[statusFor(value, threshold)].label;
  return (
    <td
      className={below ? 'below' : ''}
      style={{ background: rampColor(theme, value), color: inkOn(theme, value) }}
      title={`${title}: ${pct(value)} (${status})`}
    >
      {below && <span aria-label="below threshold">▼ </span>}
      {Math.round(value)}
    </td>
  );
}
