import { useState } from 'react';
import { assessmentsApi, outcomesApi } from '../../../api';
import { errorMessage } from '../../../api/client';
import { AsyncView, EmptyState, ErrorBanner } from '../../../components/ui/Feedback';
import FormField from '../../../components/ui/FormField';
import Modal from '../../../components/ui/Modal';
import useFetch from '../../../hooks/useFetch';
import { ASSESSMENT_TYPES, date, num, titleCase } from '../../../utils/format';

export default function AssessmentsTab({ courseId, onChanged }) {
  const assessments = useFetch(() => assessmentsApi.list(courseId), [courseId]);
  const outcomes = useFetch(() => outcomesApi.list(courseId), [courseId]);
  const [editing, setEditing] = useState(null);
  const [actionError, setActionError] = useState(null);

  const refresh = () => {
    assessments.reload();
    onChanged();
  };

  const remove = async (a) => {
    if (!window.confirm(`Delete “${a.title}”? All ${a.gradedCount} recorded scores will be deleted.`)) return;
    try {
      await assessmentsApi.remove(a.id);
      refresh();
    } catch (err) {
      setActionError(errorMessage(err));
    }
  };

  const totalWeight = (assessments.data || []).reduce((s, a) => s + Number(a.weightage), 0);

  return (
    <div className="card">
      <div className="card-header">
        <div>
          <h2>Assessments</h2>
          <p className="muted small">
            Each assessment is mapped to the outcomes it measures. Grade weightages total {num(totalWeight)}%
            {totalWeight !== 100 && (assessments.data || []).length > 0 && ' (usually 100%)'}.
          </p>
        </div>
        <button type="button" className="btn btn-primary" onClick={() => setEditing({})}
          disabled={!outcomes.data || outcomes.data.length === 0}
          title={outcomes.data?.length === 0 ? 'Add learning outcomes first' : undefined}>
          + Add assessment
        </button>
      </div>
      <ErrorBanner message={actionError} />
      <AsyncView loading={assessments.loading || outcomes.loading} error={assessments.error || outcomes.error} onRetry={refresh}>
        {() =>
          assessments.data.length === 0 ? (
            <EmptyState title="No assessments yet">
              {outcomes.data.length === 0 ? 'Add learning outcomes first, then create assessments that measure them.' : 'Create quizzes, assignments and exams and map them to outcomes.'}
            </EmptyState>
          ) : (
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Assessment</th>
                    <th>Type</th>
                    <th>Date</th>
                    <th className="num">Max marks</th>
                    <th className="num">Weight</th>
                    <th>Outcomes (mapping weight)</th>
                    <th className="num">Graded</th>
                    <th />
                  </tr>
                </thead>
                <tbody>
                  {assessments.data.map((a) => (
                    <tr key={a.id}>
                      <td>
                        <strong>{a.title}</strong>
                      </td>
                      <td>{titleCase(a.type)}</td>
                      <td>{date(a.conductedOn)}</td>
                      <td className="num">{num(a.maxMarks)}</td>
                      <td className="num">{num(a.weightage)}%</td>
                      <td>
                        {a.outcomes.length === 0 ? (
                          <span className="muted">Not mapped ⚠</span>
                        ) : (
                          a.outcomes.map((m) => `${m.outcomeCode} (${num(m.weight)})`).join(', ')
                        )}
                      </td>
                      <td className="num">{a.gradedCount}</td>
                      <td>
                        <div className="btn-row" style={{ justifyContent: 'flex-end' }}>
                          <button type="button" className="btn btn-sm" onClick={() => setEditing(a)}>
                            Edit
                          </button>
                          <button type="button" className="btn btn-sm btn-danger" onClick={() => remove(a)}>
                            Delete
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )
        }
      </AsyncView>
      {editing && (
        <AssessmentModal
          courseId={courseId}
          assessment={editing.id ? editing : null}
          outcomes={outcomes.data}
          onClose={() => setEditing(null)}
          onSaved={() => {
            setEditing(null);
            refresh();
          }}
        />
      )}
    </div>
  );
}

function AssessmentModal({ courseId, assessment, outcomes, onClose, onSaved }) {
  const [form, setForm] = useState(
    assessment
      ? {
          title: assessment.title,
          type: assessment.type,
          maxMarks: Number(assessment.maxMarks),
          weightage: Number(assessment.weightage),
          conductedOn: assessment.conductedOn || '',
        }
      : { title: '', type: 'QUIZ', maxMarks: 20, weightage: 10, conductedOn: '' },
  );
  // outcomeId → weight ('' = not mapped)
  const [weights, setWeights] = useState(() =>
    Object.fromEntries(outcomes.map((o) => [o.id, assessment?.outcomes.find((m) => m.outcomeId === o.id)?.weight ?? ''])),
  );
  const [error, setError] = useState(null);
  const [saving, setSaving] = useState(false);
  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    const mappings = Object.entries(weights)
      .filter(([, w]) => w !== '' && Number(w) > 0)
      .map(([outcomeId, weight]) => ({ outcomeId: Number(outcomeId), weight: Number(weight) }));
    if (mappings.length === 0) {
      setError('Map this assessment to at least one learning outcome.');
      return;
    }
    const body = {
      ...form,
      maxMarks: Number(form.maxMarks),
      weightage: Number(form.weightage),
      conductedOn: form.conductedOn || null,
      outcomes: mappings,
    };
    setSaving(true);
    try {
      if (assessment) await assessmentsApi.update(assessment.id, body);
      else await assessmentsApi.create(courseId, body);
      onSaved();
    } catch (err) {
      setError(errorMessage(err));
      setSaving(false);
    }
  };

  return (
    <Modal title={assessment ? 'Edit assessment' : 'New assessment'} onClose={onClose} wide>
      <ErrorBanner message={error} />
      <form onSubmit={submit}>
        <FormField label="Title" required maxLength={160} placeholder="Midterm Exam" value={form.title} onChange={set('title')} />
        <div className="form-row">
          <FormField label="Type" as="select" value={form.type} onChange={set('type')}>
            {ASSESSMENT_TYPES.map((t) => (
              <option key={t} value={t}>
                {titleCase(t)}
              </option>
            ))}
          </FormField>
          <FormField label="Date" type="date" value={form.conductedOn} onChange={set('conductedOn')} />
        </div>
        <div className="form-row">
          <FormField label="Maximum marks" type="number" min="0.01" step="0.01" required value={form.maxMarks} onChange={set('maxMarks')} />
          <FormField label="Weight in course grade (%)" type="number" min="0" max="100" step="0.01" required
            value={form.weightage} onChange={set('weightage')} />
        </div>

        <h3 style={{ margin: '6px 0 4px' }}>Outcomes measured</h3>
        <p className="muted small" style={{ marginTop: 0 }}>
          Give each outcome this assessment measures a weight (1–100): how much of the assessment targets it. Leave blank if not measured.
        </p>
        <div className="table-wrap">
          <table className="table">
            <tbody>
              {outcomes.map((o) => (
                <tr key={o.id}>
                  <td>
                    <strong>{o.code}</strong> <span className="muted">{o.title}</span>
                  </td>
                  <td className="num">
                    <input className="input input-sm" type="number" min="0" max="100" step="1" aria-label={`${o.code} weight`}
                      value={weights[o.id]} onChange={(e) => setWeights({ ...weights, [o.id]: e.target.value })} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        <div className="modal-footer">
          <button type="button" className="btn" onClick={onClose}>
            Cancel
          </button>
          <button className="btn btn-primary" disabled={saving}>
            {saving ? 'Saving…' : 'Save assessment'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
