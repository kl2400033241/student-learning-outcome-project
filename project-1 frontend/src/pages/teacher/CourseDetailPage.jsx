import { useState } from 'react';
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom';
import { coursesApi } from '../../api';
import { errorMessage } from '../../api/client';
import { AsyncView, ErrorBanner } from '../../components/ui/Feedback';
import Tabs from '../../components/ui/Tabs';
import useFetch from '../../hooks/useFetch';
import CourseFormModal from './CourseFormModal';
import AssessmentsTab from './course-tabs/AssessmentsTab';
import AttainmentTab from './course-tabs/AttainmentTab';
import GradebookTab from './course-tabs/GradebookTab';
import OutcomesTab from './course-tabs/OutcomesTab';
import ReportsTab from './course-tabs/ReportsTab';
import StudentsTab from './course-tabs/StudentsTab';

const TABS = [
  { id: 'attainment', label: 'Attainment' },
  { id: 'outcomes', label: 'Outcomes' },
  { id: 'assessments', label: 'Assessments' },
  { id: 'students', label: 'Students' },
  { id: 'gradebook', label: 'Gradebook' },
  { id: 'reports', label: 'Reports' },
];

export default function CourseDetailPage() {
  const { courseId } = useParams();
  const navigate = useNavigate();
  const [params, setParams] = useSearchParams();
  const tab = TABS.some((t) => t.id === params.get('tab')) ? params.get('tab') : 'attainment';
  const { data: course, loading, error, reload } = useFetch(() => coursesApi.get(courseId), [courseId]);
  const [editing, setEditing] = useState(false);
  const [actionError, setActionError] = useState(null);

  const remove = async () => {
    if (!window.confirm(`Delete ${course.code}? All outcomes, assessments, enrollments and scores will be removed.`)) return;
    try {
      await coursesApi.remove(course.id);
      navigate('/courses');
    } catch (err) {
      setActionError(errorMessage(err));
    }
  };

  const tabProps = { courseId: Number(courseId), course, onChanged: reload };

  return (
    <AsyncView loading={loading} error={error} onRetry={reload}>
      {() => (
        <>
          <div className="page-header">
            <div>
              <Link to="/courses" className="small">
                ← Courses
              </Link>
              <h1>
                {course.code}: {course.title}
              </h1>
              <p className="muted">
                {[course.semester, course.teacherName, `${course.studentCount} students`, `threshold ${Number(course.attainmentThreshold)}%`, `target ${Number(course.targetAttainment)}% of students`]
                  .filter(Boolean)
                  .join(' · ')}
              </p>
            </div>
            <div className="btn-row">
              <button type="button" className="btn" onClick={() => setEditing(true)}>
                Edit
              </button>
              <button type="button" className="btn btn-danger" onClick={remove}>
                Delete
              </button>
            </div>
          </div>
          <ErrorBanner message={actionError} />

          <Tabs tabs={TABS} active={tab} onChange={(id) => setParams({ tab: id }, { replace: true })} />

          {tab === 'attainment' && <AttainmentTab {...tabProps} />}
          {tab === 'outcomes' && <OutcomesTab {...tabProps} />}
          {tab === 'assessments' && <AssessmentsTab {...tabProps} />}
          {tab === 'students' && <StudentsTab {...tabProps} />}
          {tab === 'gradebook' && <GradebookTab {...tabProps} />}
          {tab === 'reports' && <ReportsTab {...tabProps} />}

          {editing && (
            <CourseFormModal
              course={course}
              onClose={() => setEditing(false)}
              onSaved={() => {
                setEditing(false);
                reload();
              }}
            />
          )}
        </>
      )}
    </AsyncView>
  );
}
