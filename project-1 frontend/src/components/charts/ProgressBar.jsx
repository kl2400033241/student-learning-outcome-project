import { pct } from '../../utils/format';

/** Horizontal bar 0–100 with an optional threshold tick and a visible value label. */
export default function ProgressBar({ value, threshold, label }) {
  const width = value === null || value === undefined ? 0 : Math.max(0, Math.min(100, value));
  return (
    <div className="progress-row" title={label ? `${label}: ${pct(value)}` : pct(value)}>
      <div
        className="progress"
        role="progressbar"
        aria-valuenow={value ?? undefined}
        aria-valuemin={0}
        aria-valuemax={100}
        aria-label={label}
      >
        <div className="progress-fill" style={{ width: `${width}%` }} />
        {threshold !== undefined && (
          <span className="progress-marker" style={{ left: `calc(${threshold}% - 1px)` }} aria-hidden="true" />
        )}
      </div>
      <span className="num small" style={{ minWidth: 48, textAlign: 'right' }}>
        {pct(value)}
      </span>
    </div>
  );
}
