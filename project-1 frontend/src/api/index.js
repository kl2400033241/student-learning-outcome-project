import client from './client';

const data = (promise) => promise.then((r) => r.data);

export const authApi = {
  login: (body) => data(client.post('/auth/login', body)),
  register: (body) => data(client.post('/auth/register', body)),
  me: () => data(client.get('/auth/me')),
};

export const usersApi = {
  search: (params) => data(client.get('/users', { params })),
  students: (q) => data(client.get('/users/students', { params: { q } })),
  create: (body) => data(client.post('/users', body)),
  update: (id, body) => data(client.put(`/users/${id}`, body)),
  setActive: (id, active) => data(client.patch(`/users/${id}/status`, { active })),
  remove: (id) => data(client.delete(`/users/${id}`)),
};

export const coursesApi = {
  list: () => data(client.get('/courses')),
  get: (id) => data(client.get(`/courses/${id}`)),
  create: (body) => data(client.post('/courses', body)),
  update: (id, body) => data(client.put(`/courses/${id}`, body)),
  remove: (id) => data(client.delete(`/courses/${id}`)),
  students: (id) => data(client.get(`/courses/${id}/students`)),
  enroll: (id, studentIds) => data(client.post(`/courses/${id}/enrollments`, { studentIds })),
  unenroll: (id, studentId) => data(client.delete(`/courses/${id}/enrollments/${studentId}`)),
};

export const outcomesApi = {
  list: (courseId) => data(client.get(`/courses/${courseId}/outcomes`)),
  create: (courseId, body) => data(client.post(`/courses/${courseId}/outcomes`, body)),
  update: (id, body) => data(client.put(`/outcomes/${id}`, body)),
  remove: (id) => data(client.delete(`/outcomes/${id}`)),
};

export const assessmentsApi = {
  list: (courseId) => data(client.get(`/courses/${courseId}/assessments`)),
  create: (courseId, body) => data(client.post(`/courses/${courseId}/assessments`, body)),
  update: (id, body) => data(client.put(`/assessments/${id}`, body)),
  remove: (id) => data(client.delete(`/assessments/${id}`)),
};

export const scoresApi = {
  gradebook: (courseId) => data(client.get(`/courses/${courseId}/gradebook`)),
  upsert: (assessmentId, scores) => data(client.put(`/assessments/${assessmentId}/scores`, { scores })),
  remove: (scoreId) => data(client.delete(`/scores/${scoreId}`)),
  list: (assessmentId) => data(client.get(`/assessments/${assessmentId}/scores`)),
};

export const attainmentApi = {
  course: (courseId) => data(client.get(`/courses/${courseId}/attainment`)),
  matrix: (courseId) => data(client.get(`/courses/${courseId}/attainment/matrix`)),
  studentProgress: (courseId, studentId) => data(client.get(`/courses/${courseId}/students/${studentId}/progress`)),
  teacherDashboard: () => data(client.get('/teacher/dashboard')),
  myDashboard: () => data(client.get('/me/dashboard')),
  myProgress: (courseId) => data(client.get(`/me/courses/${courseId}/progress`)),
};

/** Downloads a CSV through the authenticated client and saves it with the server-provided filename. */
async function download(url, fallbackName) {
  const response = await client.get(url, { responseType: 'blob' });
  const disposition = response.headers['content-disposition'] || '';
  const match = /filename\*?=(?:UTF-8'')?"?([^";]+)"?/i.exec(disposition);
  const filename = match ? decodeURIComponent(match[1]) : fallbackName;
  const href = URL.createObjectURL(response.data);
  const a = document.createElement('a');
  a.href = href;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(href);
}

export const reportsApi = {
  outcomes: (courseId) => download(`/reports/courses/${courseId}/outcomes.csv`, 'outcome-report.csv'),
  student: (courseId, studentId) =>
    download(`/reports/courses/${courseId}/students/${studentId}.csv`, 'student-report.csv'),
};
