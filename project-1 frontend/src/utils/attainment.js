/**
 * Status vocabulary shared by badges, tables and charts. Status is always shown as icon + label,
 * never color alone (colors come from the fixed status palette in styles/global.css).
 */
export const STATUS = {
  ATTAINED: { label: 'Attained', icon: '✓', tone: 'good' },
  BORDERLINE: { label: 'Borderline', icon: '~', tone: 'warning' },
  NEEDS_WORK: { label: 'Needs work', icon: '!', tone: 'serious' },
  CRITICAL: { label: 'Critical', icon: '✕', tone: 'critical' },
  NOT_ASSESSED: { label: 'Not assessed', icon: '–', tone: 'neutral' },
};

/** Status of a raw attainment % against a threshold (mirrors AttainmentCalculator.status on the server). */
export function statusFor(value, threshold) {
  if (value === null || value === undefined) return 'NOT_ASSESSED';
  if (value >= threshold + 5) return 'ATTAINED';
  if (value >= threshold) return 'BORDERLINE';
  return threshold - value > 20 ? 'CRITICAL' : 'NEEDS_WORK';
}

export const LEVEL_LABEL = {
  3: 'Level 3: target met',
  2: 'Level 2',
  1: 'Level 1',
  0: 'Level 0',
};
