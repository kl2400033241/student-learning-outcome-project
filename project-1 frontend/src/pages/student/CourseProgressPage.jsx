import { Link, useParams } from 'react-router-dom';
import { attainmentApi } from '../../api';
import ProgressView from '../../components/progress/ProgressView';
import { AsyncView } from '../../components/ui/Feedback';
import useFetch from '../../hooks/useFetch';

export default function CourseProgressPage() {
  const { courseId } = useParams();
  const { data, loading, error, reload } = useFetch(() => attainmentApi.myProgress(courseId), [courseId]);

  return (
    <AsyncView loading={loading} error={error} onRetry={reload}>
      {() => (
        <>
          <div className="page-header">
            <div>
              <Link to="/my-courses" className="small">
                ← My courses
              </Link>
              <h1>
                {data.courseCode}: {data.courseTitle}
              </h1>
              <p className="muted">Taught by {data.teacherName}</p>
            </div>
          </div>
          <ProgressView progress={data} viewer="student" />
        </>
      )}
    </AsyncView>
  );
}
