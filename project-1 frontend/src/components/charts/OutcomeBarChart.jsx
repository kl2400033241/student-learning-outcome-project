import { Bar, BarChart, CartesianGrid, Legend, ReferenceLine, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { useChartTheme } from '../../utils/chartTheme';
import { pct } from '../../utils/format';

/**
 * One bar per learning outcome (0–100 %), with a dashed line at the threshold.
 * `rows`: [{ code, title, value, compare? }]. When `compareLabel` is given a second series
 * (e.g. class average) is drawn and a legend appears; a single series is named by the card title.
 */
export default function OutcomeBarChart({ rows, threshold, thresholdLabel = 'Threshold', valueLabel, compareLabel, height = 280 }) {
  const theme = useChartTheme();
  const twoSeries = Boolean(compareLabel);

  return (
    <div style={{ width: '100%', height }}>
      <ResponsiveContainer>
        <BarChart data={rows} margin={{ top: 16, right: 72, left: -12, bottom: 0 }} barGap={2} barCategoryGap="28%">
          <CartesianGrid vertical={false} stroke={theme.grid} />
          <XAxis dataKey="code" tick={{ fill: theme.textSecondary, fontSize: 12 }} axisLine={{ stroke: theme.axis }} tickLine={false} />
          <YAxis
            domain={[0, 100]}
            ticks={[0, 25, 50, 75, 100]}
            tickFormatter={(v) => `${v}%`}
            tick={{ fill: theme.textSecondary, fontSize: 12 }}
            axisLine={false}
            tickLine={false}
          />
          <Tooltip cursor={{ fill: theme.grid, opacity: 0.5 }} content={<ChartTooltip valueLabel={valueLabel} compareLabel={compareLabel} />} />
          {twoSeries && (
            <Legend iconType="square" iconSize={10} wrapperStyle={{ fontSize: 12, color: theme.textSecondary }} />
          )}
          {threshold !== undefined && (
            <ReferenceLine
              y={threshold}
              stroke={theme.text}
              strokeDasharray="4 4"
              label={{ value: `${thresholdLabel} ${threshold}%`, position: 'right', fill: theme.textSecondary, fontSize: 11 }}
            />
          )}
          <Bar dataKey="value" name={valueLabel} fill={theme.series1} radius={[4, 4, 0, 0]} maxBarSize={36} />
          {twoSeries && <Bar dataKey="compare" name={compareLabel} fill={theme.series2} radius={[4, 4, 0, 0]} maxBarSize={36} />}
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}

function ChartTooltip({ active, payload, valueLabel, compareLabel }) {
  if (!active || !payload?.length) return null;
  const row = payload[0].payload;
  return (
    <div className="chart-tooltip">
      <div className="t-title">
        {row.code}: {row.title}
      </div>
      <div>
        {valueLabel}: <strong>{pct(row.value)}</strong>
      </div>
      {compareLabel && (
        <div>
          {compareLabel}: <strong>{pct(row.compare)}</strong>
        </div>
      )}
    </div>
  );
}
