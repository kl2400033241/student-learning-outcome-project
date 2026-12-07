import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { attainmentApi, reportsApi } from '../../api';
import { errorMessage } from '../../api/client';
import ProgressView from '../../components/progress/ProgressView';
import { AsyncView, ErrorBanner } from '../../components/ui/Feedback';
import useFetch from '../../hooks/useFetch';

export default function StudentReportPage() {
  const { courseId, studentId } = useParams();
  const { data, loading, error, reload } = useFetch(
    () => attainmentApi.studentProgress(courseId, studentId),
    [courseId, studentId],
  );
  const [downloadError, setDownloadError] = useState(null);

  const download = () => reportsApi.student(courseId, studentId).catch((e) => setDownloadError(errorMessage(e)));

  return (
    <AsyncView loading={loading} error={error} onRetry={reload}>
      {() => (
        <>
          <div className="page-header">
            <div>
              <Link to={`/courses/${courseId}`} className="small no-print">
                ← {data.courseCode}
              </Link>
              <h1>{data.studentName}</h1>
              <p className="muted">
                Progress report · {data.courseCode}: {data.courseTitle}
              </p>
            </div>
            <div className="btn-row no-print">
              <button type="button" className="btn" onClick={() => window.print()}>
                Print
              </button>
              <button type="button" className="btn btn-primary" onClick={download}>
                Download CSV
              </button>
            </div>
          </div>
          <ErrorBanner message={downloadError} />
          <ProgressView progress={data} viewer="teacher" />
        </>
      )}
    </AsyncView>
  );
}
