# Academic ERP — 3.4 Faculty Display TimeTable

Enterprise Software Development (ESD) Mini Project implementing **Problem Statement 3.4: Faculty Display TimeTable** using **React (Vite)**, **Spring Boot 3.4 (Java 17)**, **PostgreSQL 18**, and **Google OAuth 2.0 + JWT + RBAC**.

---

## Implemented Problem Statement & Deliverables

- **3.4 Faculty Display TimeTable:**
  - Authenticated faculty members view their personal weekly timetable (Monday–Saturday grid and structured course list) showing all courses they teach, **specialisation(s)**, **room number**, **building**, **term/year**, **credits**, and **enrolled count / capacity**.
  - Clicking/selecting any course displays **all students enrolled in that course** (roll number, name, email, domain/batch, specialisation, CGPA, total credits, comments) with search and CSV export.
- **Deliverable #1 (Software):**
  - Google OAuth 2.0 login (`prompt=select_account`) with **RBAC** separating **Admin** (`ADMIN`) and **Normal User / Faculty** (`FACULTY`) roles using separate Google email accounts.
  - Strict validation and centralized exception handling (`@RestControllerAdvice` + Spring Security `401`/`403` JSON handlers) ensuring expected errors return `400`/`401`/`403`/`404`/`409`, never `500`.
- **Deliverable #2 (Database Design — Single PDF):**
  - [Database_Design_3_4.pdf](file:///Users/harshjain/Downloads/ESD_Lab4/docs/Database_Design_3_4.pdf) containing the conceptual UML class diagram, logical Object-Relational (OR) mapping, and implementation SQL scripts:
    - [create_faculty_timetable.sql](file:///Users/harshjain/Downloads/ESD_Lab4/database/create_faculty_timetable.sql)
    - [alter_faculty_timetable.sql](file:///Users/harshjain/Downloads/ESD_Lab4/database/alter_faculty_timetable.sql)
    - [insert_faculty_timetable.sql](file:///Users/harshjain/Downloads/ESD_Lab4/database/insert_faculty_timetable.sql)
- **Deliverable #3 (Demo & Viva Notes):**
  - See [NOTES.md](file:///Users/harshjain/Downloads/ESD_Lab4/NOTES.md) for normal/exception flows, RBAC sequence, and a complete file-by-file change-impact guide.

---

## Project Structure

```text
ESD_Lab4/
├── README.md
├── NOTES.md
├── .env.example
├── database/
│   ├── create_faculty_timetable.sql
│   ├── alter_faculty_timetable.sql
│   └── insert_faculty_timetable.sql
├── docs/
│   ├── database_design.html
│   └── Database_Design_3_4.pdf
├── backend/                  # Spring Boot 3.4 + Security/OAuth2 + JPA + PostgreSQL
│   ├── pom.xml
│   └── src/
└── frontend/                 # React 19 + Vite + React Router
    ├── package.json
    └── src/
```

---

## Prerequisites

- **Java 17** (`/opt/homebrew/opt/openjdk@17`)
- **Maven 3.10+** (`mvn`)
- **Node.js 20+** & **npm**
- **PostgreSQL 18** running on `localhost:5432`

---

## Setup & Run Guide

### Option A: One-Command Docker Compose (Recommended — Starts Postgres + Spring Boot + React Together)

1. Install **Docker Desktop for Mac (Apple Silicon)** if not installed:
   ```bash
   brew install --cask docker
   open -a Docker
   ```
   Wait until Docker Desktop finishes starting (whale icon in menu bar is steady).
2. Ensure `.env` exists at project root (`/Users/harshjain/Downloads/ESD_Lab4/.env`) with your `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET`.
3. (Recommended) Update your two Google emails in [insert_faculty_timetable.sql](file:///Users/harshjain/Downloads/ESD_Lab4/database/insert_faculty_timetable.sql) before first boot, or update them inside the container after boot.
4. Run everything in one command:
   ```bash
   cd /Users/harshjain/Downloads/ESD_Lab4
   docker compose up --build
   ```
   - **Frontend (Nginx + React):** `http://localhost:5173`
   - **Backend (Spring Boot):** `http://localhost:8080`
   - **PostgreSQL 18 (Docker):** `localhost:5433` (avoids clashing with local Homebrew Postgres on `5432`)
5. Stop everything with `Ctrl+C` or `docker compose down` (add `-v` to wipe & re-seed the Docker database).

---

### Option B: Run Locally Without Docker

### 1. Database Setup (PostgreSQL)

Ensure PostgreSQL is running and load the 3 modular scripts into database `esd_erp_34`:

```bash
psql -d postgres -c "CREATE DATABASE esd_erp_34;"
psql -d esd_erp_34 -v ON_ERROR_STOP=1 \
  -f database/create_faculty_timetable.sql \
  -f database/alter_faculty_timetable.sql \
  -f database/insert_faculty_timetable.sql
```

### 2. Configure Google OAuth 2.0 Credentials (Two Separate Emails for Admin & Faculty)

1. Open [Google Cloud Console → APIs & Services → Credentials](https://console.cloud.google.com/apis/credentials).
2. Create (or select) an **OAuth 2.0 Client ID** of type **Web application**.
3. Add **Authorized JavaScript origins**:
   - `http://localhost:5173`
   - `http://localhost:8080`
4. Add **Authorized redirect URI**:
   - `http://localhost:8080/login/oauth2/code/google`
5. Under **OAuth consent screen → Test users** (if app is in Testing mode), add **both** of your Gmail addresses (one for `ADMIN`, one for `FACULTY`).
6. Update the seeded email addresses in PostgreSQL to match your two Google accounts:

```sql
-- Example: bind your two real Google emails to Admin and Faculty (Employee #1)
UPDATE app_users SET email = 'your-admin-email@gmail.com' WHERE user_id = 1;
UPDATE employees SET email = 'your-admin-email@gmail.com' WHERE employee_id = 4;

UPDATE app_users SET email = 'your-faculty-email@gmail.com' WHERE user_id = 2;
UPDATE employees SET email = 'your-faculty-email@gmail.com' WHERE employee_id = 1;
```

7. Copy `.env.example` to `.env` and fill in `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET`:

```bash
cp .env.example .env
```

### 3. Start Spring Boot Backend (`:8080`)

```bash
export $(grep -v '^#' .env | xargs)
JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
  mvn -f backend/pom.xml spring-boot:run
```

### 4. Start React Frontend (`:5173`)

```bash
npm --prefix frontend install
npm --prefix frontend run dev
```

Open `http://localhost:5173` in your browser.

---

## REST API Overview

| Method & Endpoint | Role | Purpose |
|---|---|---|
| `GET /api/auth/config` | Public | Returns Google OAuth configuration status and login URL |
| `GET /api/auth/me` | Authenticated | Returns current user's RBAC profile & linked employee info |
| `GET /api/faculty/timetable` | `FACULTY` | Returns logged-in faculty's courses, specialisations, rooms, and slots (supports `term`, `year`, `day`, `search`) |
| `GET /api/faculty/courses/{courseId}/students` | `FACULTY` | Returns enrolled students for a course taught by the logged-in faculty (`403` if unassigned) |
| `GET /api/admin/overview` | `ADMIN` | Dashboard counts, faculties, courses, students, and RBAC users |
| `GET /api/admin/faculties/{employeeId}/timetable` | `ADMIN` | Inspect any faculty member's timetable |
| `GET /api/admin/courses/{courseId}/students` | `ADMIN` | Inspect enrolled students of any course |
| `POST /api/admin/schedules` | `ADMIN` | Add schedule slot (checks `400` time validity and `409` room/faculty overlaps) |
| `DELETE /api/admin/schedules/{scheduleId}` | `ADMIN` | Remove a schedule slot |
| `POST /api/admin/faculty-courses` / `DELETE` | `ADMIN` | Assign or unassign faculty to a course (checks `409` schedule clashes) |
| `POST /api/admin/enrollments` / `DELETE` | `ADMIN` | Enroll or unenroll a student (checks `409` duplicates & capacity) |
| `PATCH /api/admin/users/{userId}` | `ADMIN` | Update RBAC role (`ADMIN`/`FACULTY`) or active status |

---

## Running Automated Tests

```bash
JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
  mvn -f backend/pom.xml test
```
