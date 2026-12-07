import { Legend, PolarAngleAxis, PolarGrid, PolarRadiusAxis, Radar, RadarChart, ResponsiveContainer, Tooltip } from 'recharts';
import { useChartTheme } from '../../utils/chartTheme';
import { pct } from '../../utils/format';

/** Student vs class-average outcome profile. `rows`: [{ code, title, value, compare }]. */
export default function OutcomeRadarChart({ rows, valueLabel = 'Student', compareLabel = 'Class average', height = 300 }) {
  const theme = useChartTheme();
  const data = rows.map((r) => ({ ...r, value: r.value ?? 0, compare: r.compare ?? 0 }));

  return (
    <div style={{ width: '100%', height }}>
      <ResponsiveContainer>
        <RadarChart data={data} outerRadius="72%">
          <PolarGrid stroke={theme.grid} />
          <PolarAngleAxis dataKey="code" tick={{ fill: theme.textSecondary, fontSize: 12 }} />
          <PolarRadiusAxis domain={[0, 100]} tick={false} axisLine={false} />
          <Radar name={compareLabel} dataKey="compare" stroke={theme.series2} strokeWidth={2} fill={theme.series2} fillOpacity={0.12}
            dot={{ r: 4, fill: theme.series2, stroke: theme.surface, strokeWidth: 2 }} />
          <Radar name={valueLabel} dataKey="value" stroke={theme.series1} strokeWidth={2} fill={theme.series1} fillOpacity={0.2}
            dot={{ r: 4, fill: theme.series1, stroke: theme.surface, strokeWidth: 2 }} />
          <Legend iconType="square" iconSize={10} wrapperStyle={{ fontSize: 12 }} />
          <Tooltip
            content={({ active, payload }) => {
              if (!active || !payload?.length) return null;
              const row = rows.find((r) => r.code === payload[0].payload.code);
              return (
                <div className="chart-tooltip">
                  <div className="t-title">
                    {row.code}: {row.title}
                  </div>
                  <div>
                    {valueLabel}: <strong>{pct(row.value)}</strong>
                  </div>
                  <div>
                    {compareLabel}: <strong>{pct(row.compare)}</strong>
                  </div>
                </div>
              );
            }}
          />
        </RadarChart>
      </ResponsiveContainer>
    </div>
  );
}
