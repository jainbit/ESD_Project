-- =============================================================================
-- Deliverable #2c: Implementation Design — CREATE Tables Script
-- Problem Statement 3.4: Faculty Display TimeTable (Academic ERP)
-- Target RDBMS: PostgreSQL 18
-- =============================================================================

DROP TABLE IF EXISTS student_courses CASCADE;
DROP TABLE IF EXISTS course_schedule CASCADE;
DROP TABLE IF EXISTS faculty_courses CASCADE;
DROP TABLE IF EXISTS specialisation_course CASCADE;
DROP TABLE IF EXISTS app_users CASCADE;
DROP TABLE IF EXISTS students CASCADE;
DROP TABLE IF EXISTS courses CASCADE;
DROP TABLE IF EXISTS specialisation CASCADE;
DROP TABLE IF EXISTS domains CASCADE;
DROP TABLE IF EXISTS employees CASCADE;
DROP TABLE IF EXISTS departments CASCADE;

-- 1. Departments
CREATE TABLE departments (
    department_id BIGSERIAL PRIMARY KEY,
    name          VARCHAR(100) NOT NULL UNIQUE,
    capacity      INTEGER      NOT NULL CHECK (capacity > 0)
);

-- 2. Employees (includes Faculty and Administrative Staff)
CREATE TABLE employees (
    employee_id     BIGSERIAL PRIMARY KEY,
    first_name      VARCHAR(80)  NOT NULL,
    last_name       VARCHAR(80)  NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    title           VARCHAR(100) NOT NULL,
    photograph_path VARCHAR(255),
    department      BIGINT       NOT NULL
);

-- 3. Application Users (Google OAuth + RBAC Role Mapping)
CREATE TABLE app_users (
    user_id     BIGSERIAL PRIMARY KEY,
    email       VARCHAR(150) NOT NULL UNIQUE,
    full_name   VARCHAR(160) NOT NULL,
    role        VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'FACULTY')),
    employee_id BIGINT       UNIQUE,
    is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 4. Domains (Academic Programs & Batches)
CREATE TABLE domains (
    domain_id     BIGSERIAL PRIMARY KEY,
    program       VARCHAR(100) NOT NULL,
    batch         VARCHAR(50)  NOT NULL,
    capacity      INTEGER      NOT NULL CHECK (capacity > 0),
    qualification VARCHAR(100) NOT NULL
);

-- 5. Specialisation
CREATE TABLE specialisation (
    specialisation_id BIGSERIAL PRIMARY KEY,
    code              VARCHAR(20)  NOT NULL UNIQUE,
    name              VARCHAR(120) NOT NULL,
    description       TEXT,
    year              INTEGER      NOT NULL CHECK (year >= 2000),
    credits_required  INTEGER      NOT NULL CHECK (credits_required > 0)
);

-- 6. Courses
CREATE TABLE courses (
    course_id   BIGSERIAL PRIMARY KEY,
    course_code VARCHAR(20)  NOT NULL UNIQUE,
    name        VARCHAR(150) NOT NULL,
    description TEXT,
    year        INTEGER      NOT NULL CHECK (year >= 2000),
    term        VARCHAR(30)  NOT NULL,
    faculty     VARCHAR(150),
    credits     INTEGER      NOT NULL CHECK (credits > 0),
    capacity    INTEGER      NOT NULL CHECK (capacity > 0)
);

-- 7. Specialisation_Course (Many-to-Many: Specialisation <-> Courses)
CREATE TABLE specialisation_course (
    id                BIGSERIAL PRIMARY KEY,
    specialisation_id BIGINT NOT NULL,
    course_id         BIGINT NOT NULL
);

-- 8. Faculty_Courses (Many-to-Many: Employees <-> Courses)
CREATE TABLE faculty_courses (
    id        BIGSERIAL PRIMARY KEY,
    faculty   BIGINT NOT NULL,
    course_id BIGINT NOT NULL
);

-- 9. Course_Schedule (Timetable Slots: Course -> Time, Day, Room, Building)
CREATE TABLE course_schedule (
    id        BIGSERIAL PRIMARY KEY,
    course_id BIGINT      NOT NULL,
    time      VARCHAR(30) NOT NULL,
    day       VARCHAR(15) NOT NULL CHECK (day IN ('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY')),
    room      VARCHAR(40) NOT NULL,
    building  VARCHAR(80) NOT NULL
);

-- 10. Students
CREATE TABLE students (
    student_id      BIGSERIAL PRIMARY KEY,
    roll_number     VARCHAR(30)  NOT NULL UNIQUE,
    first_name      VARCHAR(80)  NOT NULL,
    last_name       VARCHAR(80)  NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    photograph_path VARCHAR(255),
    cgpa            NUMERIC(3, 2) CHECK (cgpa >= 0.00 AND cgpa <= 10.00),
    total_credits   INTEGER      NOT NULL DEFAULT 0 CHECK (total_credits >= 0),
    graduation_year INTEGER      NOT NULL CHECK (graduation_year >= 2000),
    domain          BIGINT       NOT NULL,
    specialisation  BIGINT
);

-- 11. Student_Courses (Many-to-Many: Students <-> Courses)
CREATE TABLE student_courses (
    id         BIGSERIAL PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id  BIGINT NOT NULL,
    comments   TEXT
);
