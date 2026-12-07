# OutcomeTrack: Student Learning Outcomes Tracking & Management Platform

A full-stack platform for **outcome-based education (OBE)**. Teachers define course learning outcomes (CLOs), map assessments to them, and record scores. The system computes outcome attainment for each student and for the whole class, flags at-risk students, and gives students targeted improvement recommendations.

**Stack:** Java 21 · Spring Boot 3.5 · Spring Security + JWT · Spring Data JPA · PostgreSQL / MySQL (Spring Profiles) · React 19 + Vite · Recharts · Docker Compose

---

## Features

| Admin / Teacher | Student |
|---|---|
| Create and manage courses, with a pass threshold and class target for each course | Dashboard across all enrolled courses |
| Define learning outcomes tagged with a Bloom's taxonomy level | View course outcomes and assessment scores |
| Create assessments and map each one to outcomes with weights | Per-outcome attainment compared with the class average (bar and radar charts) |
| Enroll students | Weak areas ranked by gap, with rule-based study recommendations |
| Enter marks in a spreadsheet-style gradebook (bulk save) | |
| Class attainment per outcome, OBE level 0–3, and a student × outcome heatmap | |
| At-risk student detection | |
| Per-student progress reports (printable) and CSV exports | |
| User management (admin only) | |

Engineering highlights:
- **Layered architecture:** Controller → Service → Repository → Entity, with DTO records at the edges. Entities never leave the service layer.
- **Stateless JWT authentication with two layers of authorization:**
  - Role checks with `@PreAuthorize`.
  - Row-level checks in `CourseAccessGuard`: teachers can only reach their own courses, and students only their own data.
- **Pure, unit-tested attainment engine** (`AttainmentCalculator`) with no Spring or JPA dependencies. `AttainmentService` loads a course's data in 5 queries, so there are no N+1 queries.
- **One schema for both PostgreSQL and MySQL:** IDENTITY keys, enums stored as strings, `DECIMAL` marks, and no vendor-specific SQL.
- **Consistent JSON error format** from `@RestControllerAdvice`: `{timestamp, status, error, message, path, fieldErrors}`.
- **Tests:** an integration suite (MockMvc + H2) covering auth, validation, 401/403 rules, attainment and reports.

## How attainment is calculated

| Metric | Formula |
|---|---|
| Assessment % | `p = marks / maxMarks × 100` |
| Student outcome attainment | `A(s,o) = Σ w(a,o)·p(s,a) / Σ w(a,o)` over the graded assessments mapped to the outcome. Shows *Not assessed* until something is graded. |
| Outcome attained | `A ≥ course threshold` (default 60%) |
| Class attainment | % of assessed students who attained the outcome |
| Attainment level | 3 if ≥ course target (default 70%), 2 if ≥ 60%, 1 if ≥ 50%, otherwise 0. **Met** = level 3. |
| Weighted course score | `Σ weightage·p / Σ weightage` over graded assessments |
| Status | Attained (≥ threshold + 5), Borderline, Needs work (gap ≤ 20), Critical (gap > 20) |
| At risk | Mean attainment < threshold, **or** 2 or more critical outcomes |

Recommendations combine three things:
- The lowest-scoring assessments mapped to the weak outcome.
- A study action that fits the outcome's Bloom level.
- A prompt to meet the teacher when the gap is critical.

## Project layout

```
project-1/
├── docker-compose.yml        # postgres, mysql, backend, frontend
├── .env.example              # copy to .env
├── project-1 backend/        # Spring Boot (Maven, Eclipse-ready)
│   └── src/main/java/com/fsad/outcometrack/
│       ├── controller/  service/  service/calc/  repository/
│       ├── entity/  dto/  mapper/  security/  config/  exception/
└── project-1 frontend/       # React + Vite
    └── src/ api/  context/  hooks/  components/  pages/  utils/  styles/
```

## Run with Docker (recommended)

```bash
cp .env.example .env          # then change the passwords and JWT_SECRET
docker compose up --build
```

- Frontend: http://localhost:5173
- API: http://localhost:8080/api
- Health: http://localhost:8080/actuator/health

To switch databases, set `DB_PROFILE=mysql` (or `postgres`) in `.env` and run `docker compose up -d backend`. Both databases keep their data in named volumes; `docker compose down -v` deletes them.

### Demo accounts (seeded when `APP_SEED_ENABLED=true`)

| Role | Email | Password |
|---|---|---|
| Admin | value of `ADMIN_EMAIL` | value of `ADMIN_PASSWORD` |
| Teacher | teacher@outcometrack.dev | Teacher@123 |
| Students | student1 … student6@outcometrack.dev | Student@123 |

Student 1 is the strongest and student 6 the weakest, so different students show different dashboards. The CS305 final exam is left ungraded to demonstrate partial completion.

## Run locally (without Docker)

**Backend.** Requires JDK 21 and a running PostgreSQL or MySQL.

```bash
cd "project-1 backend"
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres   # or mysql
./mvnw test                                                  # unit + integration tests (H2)
```

Connection settings come from environment variables, with local defaults: `POSTGRES_HOST/PORT/DB/USER/PASSWORD` and `MYSQL_HOST/PORT/DATABASE/USER/PASSWORD`. See `src/main/resources/application-*.properties`.

To run it from Eclipse: *File → Import → Maven → Existing Maven Projects*, then run `OutcomeTrackApplication` with the program argument `--spring.profiles.active=postgres`.

**Frontend.** Requires Node 20.19+ or 22.12+.

```bash
cd "project-1 frontend"
npm install
npm run dev        # http://localhost:5173 (API URL from VITE_API_BASE_URL, default http://localhost:8080/api)
```

## API overview

All endpoints are under `/api` and need `Authorization: Bearer <jwt>`, except login and registration.

Roles: **A** = admin, **T** = teacher (own courses only), **S** = student (own data only).

| Area | Endpoints | Roles |
|---|---|---|
| Auth | `POST /auth/register` (creates a student) · `POST /auth/login` · `GET /auth/me` | public / any |
| Users | `GET/POST /users` · `PUT/DELETE /users/{id}` · `PATCH /users/{id}/status` | A |
| | `GET /users/students?q=` | A, T |
| Courses | `GET /courses` (scoped by role) · `GET /courses/{id}` | A, T, S |
| | `POST /courses` · `PUT/DELETE /courses/{id}` | A, T |
| Enrollment | `GET /courses/{id}/students` · `POST /courses/{id}/enrollments` · `DELETE /courses/{id}/enrollments/{sid}` | A, T |
| Outcomes | `GET /courses/{id}/outcomes` | A, T, S |
| | `POST /courses/{id}/outcomes` · `PUT/DELETE /outcomes/{id}` | A, T |
| Assessments | `GET /courses/{id}/assessments` · `GET /assessments/{id}` | A, T, S |
| | `POST /courses/{id}/assessments` · `PUT/DELETE /assessments/{id}` · `PUT /assessments/{id}/outcomes` | A, T |
| Scores | `GET/PUT /assessments/{id}/scores` (bulk upsert) · `DELETE /scores/{id}` · `GET /courses/{id}/gradebook` | A, T |
| Attainment | `GET /courses/{id}/attainment` · `GET /courses/{id}/attainment/matrix` · `GET /courses/{id}/students/{sid}/progress` · `GET /teacher/dashboard` | A, T |
| Reports | `GET /reports/courses/{id}/outcomes.csv` · `GET /reports/courses/{id}/students/{sid}.csv` | A, T |
| Student portal | `GET /me/dashboard` · `GET /me/courses/{id}/progress` | S |
