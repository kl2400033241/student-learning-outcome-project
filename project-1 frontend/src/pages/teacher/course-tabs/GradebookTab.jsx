import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { scoresApi } from '../../../api';
import { errorMessage } from '../../../api/client';
import { AsyncView, EmptyState, ErrorBanner, SuccessBanner } from '../../../components/ui/Feedback';
import useFetch from '../../../hooks/useFetch';
import { num, pct } from '../../../utils/format';

/**
 * Editable students × assessments grid. Changed cells are tracked per assessment and saved with one
 * bulk upsert call per assessment.
 */
export default function GradebookTab({ courseId, onChanged }) {
  const { data, loading, error, reload } = useFetch(() => scoresApi.gradebook(courseId), [courseId]);
  const [edits, setEdits] = useState({}); // "studentId:assessmentId" → string value
  const [saving, setSaving] = useState(false);
  const [saveError, setSaveError] = useState(null);
  const [saved, setSaved] = useState(null);

  useEffect(() => setEdits({}), [data]);

  const key = (sid, aid) => `${sid}:${aid}`;
  const valueOf = (row, aid) => {
    const k = key(row.studentId, aid);
    if (k in edits) return edits[k];
    const v = row.marks[aid];
    return v === undefined || v === null ? '' : num(v);
  };

  const dirty = Object.keys(edits).length;

  const save = async () => {
    setSaveError(null);
    setSaved(null);
    // Group edits by assessment; blank cells are ignored (scores are only ever added or changed here).
    const byAssessment = {};
    for (const [k, raw] of Object.entries(edits)) {
      if (raw === '') continue;
      const [sid, aid] = k.split(':').map(Number);
      const column = data.assessments.find((a) => a.assessmentId === aid);
      const marks = Number(raw);
      if (Number.isNaN(marks) || marks < 0 || marks > Number(column.maxMarks)) {
        const student = data.rows.find((r) => r.studentId === sid);
        setSaveError(`${student.studentName} · ${column.title}: marks must be between 0 and ${num(column.maxMarks)}.`);
        return;
      }
      (byAssessment[aid] ||= []).push({ studentId: sid, marksObtained: marks });
    }
    setSaving(true);
    try {
      for (const [aid, scores] of Object.entries(byAssessment)) {
        await scoresApi.upsert(aid, scores);
      }
      setSaved(`Saved ${dirty} score${dirty === 1 ? '' : 's'}. Attainment has been recalculated.`);
      reload();
      onChanged();
    } catch (err) {
      setSaveError(errorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="card">
      <div className="card-header">
        <div>
          <h2>Gradebook</h2>
          <p className="muted small">Type marks directly into the grid, then save. Weighted score uses each assessment’s course weight.</p>
        </div>
        <div className="btn-row">
          {dirty > 0 && (
            <button type="button" className="btn" onClick={() => setEdits({})} disabled={saving}>
              Discard
            </button>
          )}
          <button type="button" className="btn btn-primary" onClick={save} disabled={saving || dirty === 0}>
            {saving ? 'Saving…' : dirty > 0 ? `Save ${dirty} change${dirty === 1 ? '' : 's'}` : 'Saved'}
          </button>
        </div>
      </div>
      <ErrorBanner message={saveError} />
      <SuccessBanner message={saved} />
      <AsyncView loading={loading} error={error} onRetry={reload}>
        {() =>
          data.rows.length === 0 || data.assessments.length === 0 ? (
            <EmptyState title={data.rows.length === 0 ? 'No students enrolled' : 'No assessments yet'}>
              The gradebook needs at least one enrolled student and one assessment.
            </EmptyState>
          ) : (
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Student</th>
                    {data.assessments.map((a) => (
                      <th key={a.assessmentId} className="num" title={`${a.title} · weight ${num(a.weightage)}%`}>
                        {a.title.length > 18 ? `${a.title.slice(0, 17)}…` : a.title}
                        <div className="muted" style={{ textTransform: 'none', fontWeight: 400 }}>
                          / {num(a.maxMarks)}
                        </div>
                      </th>
                    ))}
                    <th className="num">Weighted</th>
                  </tr>
                </thead>
                <tbody>
                  {data.rows.map((row) => (
                    <tr key={row.studentId}>
                      <td style={{ whiteSpace: 'nowrap' }}>
                        <Link to={`/courses/${courseId}/students/${row.studentId}`}>{row.studentName}</Link>
                      </td>
                      {data.assessments.map((a) => {
                        const k = key(row.studentId, a.assessmentId);
                        const changed = k in edits;
                        return (
                          <td key={a.assessmentId} className="num">
                            <input
                              className="input input-sm num"
                              type="number"
                              min="0"
                              max={Number(a.maxMarks)}
                              step="0.5"
                              aria-label={`${row.studentName} – ${a.title}`}
                              style={changed ? { outline: '2px solid var(--warning)' } : undefined}
                              value={valueOf(row, a.assessmentId)}
                              placeholder="–"
                              onChange={(e) => setEdits({ ...edits, [k]: e.target.value })}
                            />
                          </td>
                        );
                      })}
                      <td className="num">
                        <strong>{pct(row.weightedScore)}</strong>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )
        }
      </AsyncView>
    </div>
  );
}
