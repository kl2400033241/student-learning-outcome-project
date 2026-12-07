/** 72.456 → "72.5%"; null → "—" */
export function pct(value, digits = 1) {
  if (value === null || value === undefined || Number.isNaN(value)) return '—';
  return `${Number(value).toFixed(digits).replace(/\.0+$/, '')}%`;
}

/** 12.50 → "12.5"; null → "—" */
export function num(value) {
  if (value === null || value === undefined || value === '') return '—';
  return String(Number(value)).replace(/\.0+$/, '');
}

export function date(value) {
  if (!value) return '—';
  return new Date(value).toLocaleDateString(undefined, { year: 'numeric', month: 'short', day: 'numeric' });
}

export function titleCase(enumValue) {
  if (!enumValue) return '';
  return enumValue.charAt(0) + enumValue.slice(1).toLowerCase().replace(/_/g, ' ');
}

export const ASSESSMENT_TYPES = ['QUIZ', 'ASSIGNMENT', 'LAB', 'MIDTERM', 'FINAL', 'PROJECT'];
export const BLOOM_LEVELS = ['REMEMBER', 'UNDERSTAND', 'APPLY', 'ANALYZE', 'EVALUATE', 'CREATE'];
export const ROLES = ['ADMIN', 'TEACHER', 'STUDENT'];
