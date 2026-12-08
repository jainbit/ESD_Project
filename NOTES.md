# ESD Mini Project Notes & Viva-Voce Guide — Problem Statement 3.4

**Slice:** `3.4 Faculty Display TimeTable` (Academic ERP)  
**Stack:** React (Vite) · Spring Boot 3.4 (Java 17) · PostgreSQL 18 · Google OAuth 2.0 + JWT + RBAC

---

## 1. Deliverable #3a — Normal Flow Walkthrough (Happy Path)

### Flow A: Faculty Login & Timetable + Enrolled Students Inspection
1. **Login Initiation (`LoginPage.jsx`):** User clicks **Sign in with Google**, navigating the browser to `GET http://localhost:8080/oauth2/authorization/google`.
2. **Account Chooser (`PromptSelectAccountResolver.java`):** Spring Security appends `prompt=select_account` so Google always displays the account picker (making switching between Admin and Faculty accounts seamless).
3. **OAuth Callback (`OAuth2AuthenticationSuccessHandler.java`):**
   - Google returns the authenticated `OAuth2User` with verified `email`.
   - `AppUserRepository.findByEmailIgnoreCaseWithEmployee(email)` looks up the user in `app_users` joined with `employees` and `departments`.
   - `JwtService.generateToken(appUser)` signs an HS256 JWT containing `sub=email`, `userId`, `fullName`, `role=FACULTY`, `employeeId`.
   - Redirects to `http://localhost:5173/oauth/callback#token=<jwt>`.
4. **Frontend Session Hydration (`OAuthCallbackPage.jsx` → `AuthContext.jsx`):**
   - Extracts `#token=` from URL hash, stores it in `localStorage` (`erp_jwt`), calls `GET /api/auth/me`, and routes the `FACULTY` user to `/faculty/timetable`.
5. **Load Timetable (`FacultyDashboard.jsx` → `FacultyTimetableController` → `FacultyTimetableService` → `TimetableAssemblyHelper`):**
   - `JwtAuthenticationFilter` validates Bearer JWT and reloads active status/role from `app_users` into `SecurityContextHolder`.
   - `GET /api/faculty/timetable` queries `faculty_courses`, `courses`, `specialisation_course` (+ `specialisation`), `course_schedule`, and aggregate enrollment counts from `student_courses`.
   - Returns `FacultyTimetableResponse` with `faculty` profile, `courses` (including specialisations and schedules), and sorted `slots` (including `day`, `time`, `room`, `building`).
   - UI renders **Weekly Grid** (Monday–Saturday) and **Course List** table, with Term/Year/Day/Search filters.
6. **Select Course → View Enrolled Students:**
   - Faculty clicks any course card/row → frontend calls `GET /api/faculty/courses/{courseId}/students`.
   - `FacultyTimetableService.getEnrolledStudentsForCourse` verifies course existence AND checks `faculty_courses` ownership for `principal.employeeId()`.
   - Queries `student_courses` joined with `students`, `domains`, and `specialisation`.
   - `EnrolledStudentsPanel.jsx` renders the student roster table (roll number, name, email, domain/batch, specialisation, CGPA, total credits, comments) with live search and CSV export.

### Flow B: Admin Login & Management Flow
1. User signs in with the separate **Admin** Google email (`role = ADMIN` in `app_users`).
2. `OAuthCallbackPage.jsx` routes to `/admin/dashboard`.
3. Admin can:
   - Inspect any faculty member's timetable (`GET /api/admin/faculties/{employeeId}/timetable`) and any course's enrolled students (`GET /api/admin/courses/{courseId}/students`).
   - Create/delete schedule slots (`POST /api/admin/schedules`, `DELETE /api/admin/schedules/{id}`), assign/unassign faculty (`POST/DELETE /api/admin/faculty-courses`), enroll/unenroll students (`POST/DELETE /api/admin/enrollments`), and manage RBAC users (`PATCH /api/admin/users/{userId}`).

---

## 2. Deliverable #3b — Exception Flows & Error Handling (Zero `500`s for Expected Errors)

All expected errors are intercepted by `GlobalExceptionHandler.java` (`@RestControllerAdvice`) or Spring Security's `RestAuthenticationEntryPoint` / `RestAccessDeniedHandler`, returning a consistent `ApiError` JSON payload (`timestamp`, `status`, `error`, `code`, `message`, `path`, `fieldErrors`) rendered in `ErrorAlert.jsx`.

| Scenario | Trigger | Handler / Exception | HTTP Status & `code` |
|---|---|---|---|
| Missing / tampered / expired JWT | Request to `/api/faculty/**` without valid `Authorization: Bearer ...` | `RestAuthenticationEntryPoint` | `401 UNAUTHORIZED` |
| Unregistered Google account signs in | Google email not present in `app_users` | `OAuth2AuthenticationSuccessHandler` | Redirect to `/login` with `403 USER_NOT_REGISTERED` |
| Deactivated user signs in | `app_users.is_active = false` | `OAuth2AuthenticationSuccessHandler` / `JwtAuthenticationFilter` | Redirect `USER_INACTIVE` / `401 UNAUTHORIZED` |
| Faculty calls Admin endpoint (or Admin calls Faculty endpoint) | Role mismatch in `SecurityConfig` / `@PreAuthorize` | `RestAccessDeniedHandler` / `AccessDeniedException` | `403 FORBIDDEN` |
| Faculty requests another faculty's course roster | Faculty 1 calls `GET /api/faculty/courses/5/students` (taught by Faculty 2) | `ForbiddenOperationException` | `403 COURSE_ACCESS_DENIED` |
| Course / Faculty / Schedule / Student not found | `GET /api/faculty/courses/99999/students` or `DELETE /api/admin/schedules/999` | `ResourceNotFoundException` | `404 COURSE_NOT_FOUND` (etc.) |
| Invalid day filter or non-numeric path ID | `?day=FUNDAY` or `/courses/abc/students` | `BadRequestException` / `MethodArgumentTypeMismatchException` | `400 INVALID_DAY` / `INVALID_PARAMETER_TYPE` |
| Invalid time format or `start >= end` | `POST /api/admin/schedules` with `"14:00 - 12:00"` or missing fields | `TimeSlotParser` (`BadRequestException`) / `@Valid` (`MethodArgumentNotValidException`) | `400 INVALID_TIME_RANGE` / `VALIDATION_FAILED` |
| Room & building double-booking | Two courses scheduled in same room+building at overlapping day+time | `ConflictException` in `AdminTimetableService.createSchedule` | `409 ROOM_SCHEDULE_CONFLICT` |
| Faculty time clash | Scheduling or assigning a course that overlaps an instructor's existing slot | `ConflictException` in `AdminTimetableService` | `409 FACULTY_SCHEDULE_CONFLICT` |
| Duplicate enrollment or capacity exceeded | Enrolling an already-enrolled student or when `enrolled >= capacity` | `ConflictException` in `AdminTimetableService.enrollStudent` | `409 DUPLICATE_ENROLLMENT` / `COURSE_CAPACITY_EXCEEDED` |
| Admin tries to deactivate/demote self | `PATCH /api/admin/users/{selfId}` with `active=false` or `role=FACULTY` | `ConflictException` | `409 SELF_DEACTIVATION_FORBIDDEN` |
| Empty course roster / empty filter match | Selecting `CS514` (0 students) or filtering by unused term | Normal `200 OK` with empty arrays | Clean UI empty-state message |

---

## 3. Deliverable #3c — Google OAuth + RBAC Design

- **Why separate email accounts?** Deliverable #1d mandates separate emails for **Admin** and **Normal User**. Both are stored in `app_users` with `role IN ('ADMIN', 'FACULTY')`.
- **Stateless API Auth:** API endpoints (`/api/**`) disable session-based security context (`NullSecurityContextRepository`), so every API call strictly requires a signed Bearer JWT verified by `JwtAuthenticationFilter`.
- **Active DB check on every request:** `JwtAuthenticationFilter` looks up the user in `app_users` on each request so role changes or account deactivations take effect immediately.
- **Role separation:**
  - `ROLE_FACULTY` -> `/api/faculty/**` (plus course-ownership check against `faculty_courses`).
  - `ROLE_ADMIN` -> `/api/admin/**`.

---

## 4. Deliverable #3d — Change-Impact Map (Where to Edit for New / Modified Features)

During viva voce, if asked *"Where in the codebase would you make changes to introduce or modify a feature?"*, use this exact layer-by-layer checklist:

### Case 1: Add a New Column/Field (e.g., `attendance_percentage` on `student_courses` or `syllabus_url` on `courses`)
1. **Database DDL & Seed:**
   - [database/create_faculty_timetable.sql](file:///Users/harshjain/Downloads/ESD_Lab4/database/create_faculty_timetable.sql) (add column + `CHECK` constraint)
   - [database/insert_faculty_timetable.sql](file:///Users/harshjain/Downloads/ESD_Lab4/database/insert_faculty_timetable.sql) (populate sample values)
2. **Backend Entity:**
   - [StudentCourse.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/main/java/com/esd/timetable/entity/StudentCourse.java) or [Course.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/main/java/com/esd/timetable/entity/Course.java) (add `@Column` field + getter/setter; Hibernate `ddl-auto: validate` verifies schema match at startup)
3. **Backend DTO & Mapper:**
   - [EnrolledStudentDto.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/main/java/com/esd/timetable/dto/EnrolledStudentDto.java) or [TimetableCourseDto.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/main/java/com/esd/timetable/dto/TimetableCourseDto.java)
   - [TimetableAssemblyHelper.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/main/java/com/esd/timetable/service/TimetableAssemblyHelper.java) (map the field into DTO)
4. **Frontend UI:**
   - [EnrolledStudentsPanel.jsx](file:///Users/harshjain/Downloads/ESD_Lab4/frontend/src/components/EnrolledStudentsPanel.jsx) (add column in table & CSV export) or [TimetableGrid.jsx](file:///Users/harshjain/Downloads/ESD_Lab4/frontend/src/components/TimetableGrid.jsx)
5. **Tests:**
   - [TimetableIntegrationTest.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/test/java/com/esd/timetable/TimetableIntegrationTest.java)

### Case 2: Add a New Filter / Query Parameter (e.g., filter timetable by `specialisationCode` or `building`)
1. **Backend Controller:** [FacultyTimetableController.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/main/java/com/esd/timetable/controller/FacultyTimetableController.java) (and [AdminTimetableController.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/main/java/com/esd/timetable/controller/AdminTimetableController.java) if shared) — add `@RequestParam(required = false)`.
2. **Backend Service / Helper:** [FacultyTimetableService.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/main/java/com/esd/timetable/service/FacultyTimetableService.java) & [TimetableAssemblyHelper.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/main/java/com/esd/timetable/service/TimetableAssemblyHelper.java) (`buildFacultyTimetable` predicate + validation).
3. **Frontend Filter Bar:** [FacultyDashboard.jsx](file:///Users/harshjain/Downloads/ESD_Lab4/frontend/src/pages/FacultyDashboard.jsx) (state, dropdown/input, query string, reset button).

### Case 3: Add a New Role (e.g., `TA` or `DEAN`)
1. **Database:** `CHECK (role IN (...))` in [create_faculty_timetable.sql](file:///Users/harshjain/Downloads/ESD_Lab4/database/create_faculty_timetable.sql).
2. **Backend Enum & Security:**
   - [Role.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/main/java/com/esd/timetable/entity/Role.java)
   - [SecurityConfig.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/main/java/com/esd/timetable/config/SecurityConfig.java) (add `.requestMatchers("/api/ta/**").hasRole("TA")`)
   - New Controller + `@PreAuthorize("hasRole('TA')")`
3. **Frontend Routing & UI:**
   - [OAuthCallbackPage.jsx](file:///Users/harshjain/Downloads/ESD_Lab4/frontend/src/pages/OAuthCallbackPage.jsx) (post-login redirect switch)
   - [App.jsx](file:///Users/harshjain/Downloads/ESD_Lab4/frontend/src/App.jsx) (`<RequireRole allowedRole="TA">`)
   - [Navbar.jsx](file:///Users/harshjain/Downloads/ESD_Lab4/frontend/src/components/Navbar.jsx) (role badge)

### Case 4: Add a New Business Validation / Conflict Rule (e.g., max weekly teaching hours per faculty)
1. **Exception Type:** Reuse [ConflictException.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/main/java/com/esd/timetable/exception/ConflictException.java) or [BadRequestException.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/main/java/com/esd/timetable/exception/BadRequestException.java) (already mapped to `409`/`400` in [GlobalExceptionHandler.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/main/java/com/esd/timetable/exception/GlobalExceptionHandler.java)).
2. **Service Logic:** Add check in [AdminTimetableService.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/main/java/com/esd/timetable/service/AdminTimetableService.java) (or [TimeSlotParser.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/main/java/com/esd/timetable/service/TimeSlotParser.java)).
3. **Frontend:** [ErrorAlert.jsx](file:///Users/harshjain/Downloads/ESD_Lab4/frontend/src/components/ErrorAlert.jsx) automatically renders any structured `ApiError` returned by the backend.
4. **Test:** Add assertion in [TimetableIntegrationTest.java](file:///Users/harshjain/Downloads/ESD_Lab4/backend/src/test/java/com/esd/timetable/TimetableIntegrationTest.java).
