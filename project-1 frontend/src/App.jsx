import { lazy, Suspense } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import AppLayout from './components/layout/AppLayout';
import ProtectedRoute from './components/layout/ProtectedRoute';
import { Loader } from './components/ui/Feedback';
import { homePathFor, useAuth } from './context/AuthContext';
import LoginPage from './pages/auth/LoginPage';
import RegisterPage from './pages/auth/RegisterPage';
import NotFoundPage from './pages/NotFoundPage';

// Pages are loaded on demand so the login screen doesn't download the chart library.
const TeacherDashboard = lazy(() => import('./pages/teacher/TeacherDashboard'));
const CoursesPage = lazy(() => import('./pages/teacher/CoursesPage'));
const CourseDetailPage = lazy(() => import('./pages/teacher/CourseDetailPage'));
const StudentReportPage = lazy(() => import('./pages/teacher/StudentReportPage'));
const UsersPage = lazy(() => import('./pages/admin/UsersPage'));
const StudentDashboard = lazy(() => import('./pages/student/StudentDashboard'));
const MyCoursesPage = lazy(() => import('./pages/student/MyCoursesPage'));
const CourseProgressPage = lazy(() => import('./pages/student/CourseProgressPage'));

function HomeRedirect() {
  const { user, loading } = useAuth();
  if (loading) return <Loader />;
  return <Navigate to={homePathFor(user)} replace />;
}

export default function App() {
  return (
    <Suspense fallback={<Loader />}>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/" element={<HomeRedirect />} />

        <Route element={<ProtectedRoute />}>
          <Route element={<AppLayout />}>
            <Route element={<ProtectedRoute roles={['ADMIN', 'TEACHER']} />}>
              <Route path="/teacher" element={<TeacherDashboard />} />
              <Route path="/courses" element={<CoursesPage />} />
              <Route path="/courses/:courseId" element={<CourseDetailPage />} />
              <Route path="/courses/:courseId/students/:studentId" element={<StudentReportPage />} />
            </Route>
            <Route element={<ProtectedRoute roles={['ADMIN']} />}>
              <Route path="/admin/users" element={<UsersPage />} />
            </Route>
            <Route element={<ProtectedRoute roles={['STUDENT']} />}>
              <Route path="/student" element={<StudentDashboard />} />
              <Route path="/my-courses" element={<MyCoursesPage />} />
              <Route path="/my-courses/:courseId" element={<CourseProgressPage />} />
            </Route>
            <Route path="*" element={<NotFoundPage />} />
          </Route>
        </Route>
      </Routes>
    </Suspense>
  );
}
