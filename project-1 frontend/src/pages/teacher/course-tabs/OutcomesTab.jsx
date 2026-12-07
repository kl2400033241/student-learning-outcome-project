import { useState } from 'react';
import { outcomesApi } from '../../../api';
import { errorMessage } from '../../../api/client';
import { AsyncView, EmptyState, ErrorBanner } from '../../../components/ui/Feedback';
import FormField from '../../../components/ui/FormField';
import Modal from '../../../components/ui/Modal';
import useFetch from '../../../hooks/useFetch';
import { BLOOM_LEVELS, titleCase } from '../../../utils/format';

export default function OutcomesTab({ courseId, onChanged }) {
  const { data, loading, error, reload } = useFetch(() => outcomesApi.list(courseId), [courseId]);
  const [editing, setEditing] = useState(null); // null | {} (new) | outcome
  const [actionError, setActionError] = useState(null);

  const refresh = () => {
    reload();
    onChanged();
  };

  const remove = async (o) => {
    if (!window.confirm(`Delete ${o.code}? Its assessment mappings will be removed too.`)) return;
    try {
      await outcomesApi.remove(o.id);
      refresh();
    } catch (err) {
      setActionError(errorMessage(err));
    }
  };

  return (
    <div className="card">
      <div className="card-header">
        <div>
          <h2>Learning outcomes</h2>
          <p className="muted small">What students should be able to do by the end of the course</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={() => setEditing({})}>
          + Add outcome
        </button>
      </div>
      <ErrorBanner message={actionError} />
      <AsyncView loading={loading} error={error} onRetry={reload}>
        {() =>
          data.length === 0 ? (
            <EmptyState title="No outcomes yet">Add outcomes like “CLO1: Explain asymptotic complexity”.</EmptyState>
          ) : (
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Code</th>
                    <th>Outcome</th>
                    <th>Bloom level</th>
                    <th />
                  </tr>
                </thead>
                <tbody>
                  {data.map((o) => (
                    <tr key={o.id}>
                      <td>
                        <strong>{o.code}</strong>
                      </td>
                      <td>
                        {o.title}
                        {o.description && <div className="small muted">{o.description}</div>}
                      </td>
                      <td>{titleCase(o.bloomLevel)}</td>
                      <td>
                        <div className="btn-row" style={{ justifyContent: 'flex-end' }}>
                          <button type="button" className="btn btn-sm" onClick={() => setEditing(o)}>
                            Edit
                          </button>
                          <button type="button" className="btn btn-sm btn-danger" onClick={() => remove(o)}>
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
        <OutcomeModal
          courseId={courseId}
          outcome={editing.id ? editing : null}
          nextCode={`CLO${(data?.length || 0) + 1}`}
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

function OutcomeModal({ courseId, outcome, nextCode, onClose, onSaved }) {
  const [form, setForm] = useState(
    outcome
      ? { code: outcome.code, title: outcome.title, description: outcome.description || '', bloomLevel: outcome.bloomLevel }
      : { code: nextCode, title: '', description: '', bloomLevel: 'APPLY' },
  );
  const [error, setError] = useState(null);
  const [saving, setSaving] = useState(false);
  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      if (outcome) await outcomesApi.update(outcome.id, form);
      else await outcomesApi.create(courseId, form);
      onSaved();
    } catch (err) {
      setError(errorMessage(err));
      setSaving(false);
    }
  };

  return (
    <Modal title={outcome ? `Edit ${outcome.code}` : 'New learning outcome'} onClose={onClose}>
      <ErrorBanner message={error} />
      <form onSubmit={submit}>
        <div className="form-row">
          <FormField label="Code" required maxLength={20} value={form.code} onChange={set('code')} />
          <FormField label="Bloom level" as="select" value={form.bloomLevel} onChange={set('bloomLevel')}
            hint="Shapes the study recommendations students get">
            {BLOOM_LEVELS.map((b) => (
              <option key={b} value={b}>
                {titleCase(b)}
              </option>
            ))}
          </FormField>
        </div>
        <FormField label="Outcome statement" required maxLength={200} placeholder="Apply graph algorithms to solve routing problems"
          value={form.title} onChange={set('title')} />
        <FormField label="Description (optional)" as="textarea" rows={3} maxLength={2000} value={form.description} onChange={set('description')} />
        <div className="modal-footer">
          <button type="button" className="btn" onClick={onClose}>
            Cancel
          </button>
          <button className="btn btn-primary" disabled={saving}>
            {saving ? 'Saving…' : 'Save outcome'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
