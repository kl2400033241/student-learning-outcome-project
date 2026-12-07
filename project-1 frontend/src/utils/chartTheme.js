import { useEffect, useState } from 'react';

/*
 * Chart colors (validated with the dataviz palette validator, light + dark):
 * series 1 = blue (the student / the class), series 2 = orange (comparison: class average).
 * Orange is below 3:1 on white, so every chart ships with a data table next to it.
 */
const LIGHT = {
  series1: '#257de0',
  series2: '#f47230',
  surface: '#ffffff',
  text: '#191919',
  textSecondary: '#666666',
  grid: '#e7e7e7',
  axis: '#c2c2c2',
  critical: '#dc3c3d',
  // Sequential blue ramp for the heatmap, light → dark
  ramp: ['#cce3fd', '#9dc8f7', '#6aabf1', '#338ced', '#2370cd', '#1757ac', '#0e3d7e'],
};

const DARK = {
  series1: '#338ced',
  series2: '#e76624',
  surface: '#191919',
  text: '#efefef',
  textSecondary: '#9c9c9c',
  grid: '#303030',
  axis: '#474747',
  critical: '#dc3c3d',
  ramp: ['#0e3d7e', '#0f4a96', '#1757ac', '#1b64be', '#2370cd', '#338ced', '#6aabf1'],
};

const query = '(prefers-color-scheme: dark)';

export function useChartTheme() {
  const [dark, setDark] = useState(() => window.matchMedia?.(query).matches ?? false);
  useEffect(() => {
    const mq = window.matchMedia?.(query);
    if (!mq) return undefined;
    const onChange = (e) => setDark(e.matches);
    mq.addEventListener('change', onChange);
    return () => mq.removeEventListener('change', onChange);
  }, []);
  return dark ? DARK : LIGHT;
}

/** Index into the sequential ramp for a 0–100 value. */
export function rampColor(theme, value) {
  if (value === null || value === undefined) return null;
  const steps = theme.ramp.length;
  const idx = Math.min(steps - 1, Math.max(0, Math.floor((value / 100) * steps)));
  return theme.ramp[idx];
}

/** Ink that stays readable on a ramp cell. */
export function inkOn(theme, value) {
  if (theme === DARK) return value >= 86 ? '#0b0b0b' : '#ffffff';
  return value >= 43 ? '#ffffff' : '#191919';
}
