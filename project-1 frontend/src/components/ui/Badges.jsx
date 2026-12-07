import { STATUS } from '../../utils/attainment';
import { titleCase } from '../../utils/format';

/** Outcome status: always icon + label, never color alone. */
export function StatusBadge({ status }) {
  const s = STATUS[status] || STATUS.NOT_ASSESSED;
  return (
    <span className={`badge tone-${s.tone}`}>
      <span className="badge-dot" aria-hidden="true">
        {s.icon}
      </span>
      {s.label}
    </span>
  );
}

/** OBE attainment level 0–3. Level 3 = target met. */
export function LevelBadge({ level, assessed = true }) {
  if (!assessed) return <StatusBadge status="NOT_ASSESSED" />;
  const tone = level === 3 ? 'good' : level === 2 ? 'warning' : level === 1 ? 'serious' : 'critical';
  const icon = level === 3 ? '✓' : level;
  return (
    <span className={`badge tone-${tone}`}>
      <span className="badge-dot" aria-hidden="true">
        {icon}
      </span>
      {level === 3 ? 'Met (L3)' : `Level ${level}`}
    </span>
  );
}

export function RoleBadge({ role }) {
  return <span className="badge badge-role">{titleCase(role)}</span>;
}
