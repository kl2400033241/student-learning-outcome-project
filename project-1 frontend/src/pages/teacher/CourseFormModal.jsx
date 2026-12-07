import { useEffect, useState } from 'react';
import { coursesApi, usersApi } from '../../api';
import { errorMessage } from '../../api/client';
import { ErrorBanner } from '../../components/ui/Feedback';
import FormField from '../../components/ui/FormField';
import Modal from '../../components/ui/Modal';
import { useAuth } from '../../context/AuthContext';

const EMPTY = { code: '', title: '', description: '', semester: '', credits: '', attainmentThreshold: 60, targetAttainment: 70, teacherId: '' };

/** Create (course = null) or edit a course. Admins can pick the owning teacher. */
export default function CourseFormModal({ course, onClose, onSaved }) {
  const { user } = useAuth();
  const isAdmin = user.role === 'ADMIN';
  const [form, setForm] = useState(() =>
    course
      ? {
          code: course.code,
          title: course.title,
          description: course.description || '',
          semester: course.semester || '',
          credits: course.credits ?? '',
          attainmentThreshold: Number(course.attainmentThreshold),
          targetAttainment: Number(course.targetAttainment),
          teacherId: course.teacherId,
        }
      : EMPTY,
  );
  const [teachers, setTeachers] = useState([]);
  const [error, setError] = useState(null);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (!isAdmin) return;
    Promise.all([usersApi.search({ role: 'TEACHER', size: 100 }), usersApi.search({ role: 'ADMIN', size: 100 })])
      .then(([t, a]) => setTeachers([...t.content, ...a.content]))
      .catch(() => setTeachers([]));
  }, [isAdmin]);

  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError(null);
    const body = {
      ...form,
      credits: form.credits === '' ? null : Number(form.credits),
      attainmentThreshold: Number(form.attainmentThreshold),
      targetAttainment: Number(form.targetAttainment),
      teacherId: isAdmin && form.teacherId ? Number(form.teacherId) : null,
    };
    try {
      const saved = course ? await coursesApi.update(course.id, body) : await coursesApi.create(body);
      onSaved(saved);
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <Modal title={course ? 'Edit course' : 'New course'} onClose={onClose}>
      <ErrorBanner message={error} />
      <form onSubmit={submit}>
        <div className="form-row">
          <FormField label="Course code" required maxLength={20} placeholder="CS301" value={form.code} onChange={set('code')} />
          <FormField label="Semester" maxLength={40} placeholder="Fall 2026" value={form.semester} onChange={set('semester')} />
        </div>
        <FormField label="Title" required maxLength={160} value={form.title} onChange={set('title')} />
        <FormField label="Description" as="textarea" rows={3} maxLength={2000} value={form.description} onChange={set('description')} />
        <div className="form-row">
          <FormField label="Attainment threshold (%)" type="number" min={1} max={100} required
            hint="Score a student needs on an outcome to attain it" value={form.attainmentThreshold} onChange={set('attainmentThreshold')} />
          <FormField label="Target (% of students)" type="number" min={1} max={100} required
            hint="Share of students that must attain an outcome (level 3)" value={form.targetAttainment} onChange={set('targetAttainment')} />
        </div>
        <div className="form-row">
          <FormField label="Credits" type="number" min={0} max={20} value={form.credits} onChange={set('credits')} />
          {isAdmin && (
            <FormField label="Teacher" as="select" value={form.teacherId} onChange={set('teacherId')}>
              <option value="">Me ({user.fullName})</option>
              {teachers
                .filter((t) => t.id !== user.id)
                .map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.fullName}
                  </option>
                ))}
            </FormField>
          )}
        </div>
        <div className="modal-footer">
          <button type="button" className="btn" onClick={onClose}>
            Cancel
          </button>
          <button className="btn btn-primary" disabled={saving}>
            {saving ? 'Saving…' : 'Save course'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
