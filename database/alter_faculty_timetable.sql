-- =============================================================================
-- Deliverable #2c: Implementation Design — ALTER Tables (FKs, Unique Keys, Indexes)
-- Problem Statement 3.4: Faculty Display TimeTable (Academic ERP)
-- =============================================================================

-- Foreign Keys on Employees
ALTER TABLE employees
    ADD CONSTRAINT fk_employees_department
        FOREIGN KEY (department) REFERENCES departments (department_id)
        ON UPDATE CASCADE ON DELETE RESTRICT;

-- Foreign Keys on App Users (RBAC)
ALTER TABLE app_users
    ADD CONSTRAINT fk_app_users_employee
        FOREIGN KEY (employee_id) REFERENCES employees (employee_id)
        ON UPDATE CASCADE ON DELETE SET NULL;

-- Foreign Keys & Unique Constraints on Specialisation_Course
ALTER TABLE specialisation_course
    ADD CONSTRAINT fk_spec_course_specialisation
        FOREIGN KEY (specialisation_id) REFERENCES specialisation (specialisation_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    ADD CONSTRAINT fk_spec_course_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    ADD CONSTRAINT uq_specialisation_course
        UNIQUE (specialisation_id, course_id);

-- Foreign Keys & Unique Constraints on Faculty_Courses
ALTER TABLE faculty_courses
    ADD CONSTRAINT fk_faculty_courses_employee
        FOREIGN KEY (faculty) REFERENCES employees (employee_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    ADD CONSTRAINT fk_faculty_courses_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    ADD CONSTRAINT uq_faculty_course
        UNIQUE (faculty, course_id);

-- Foreign Keys & Unique Constraints on Course_Schedule
ALTER TABLE course_schedule
    ADD CONSTRAINT fk_course_schedule_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    ADD CONSTRAINT uq_room_day_time_slot
        UNIQUE (day, time, room, building);

-- Foreign Keys on Students
ALTER TABLE students
    ADD CONSTRAINT fk_students_domain
        FOREIGN KEY (domain) REFERENCES domains (domain_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    ADD CONSTRAINT fk_students_specialisation
        FOREIGN KEY (specialisation) REFERENCES specialisation (specialisation_id)
        ON UPDATE CASCADE ON DELETE SET NULL;

-- Foreign Keys & Unique Constraints on Student_Courses
ALTER TABLE student_courses
    ADD CONSTRAINT fk_student_courses_student
        FOREIGN KEY (student_id) REFERENCES students (student_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    ADD CONSTRAINT fk_student_courses_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    ADD CONSTRAINT uq_student_course
        UNIQUE (student_id, course_id);

-- Performance Indexes for Timetable & Enrollment Queries
CREATE INDEX idx_faculty_courses_faculty ON faculty_courses (faculty);
CREATE INDEX idx_course_schedule_course ON course_schedule (course_id);
CREATE INDEX idx_course_schedule_day ON course_schedule (day);
CREATE INDEX idx_student_courses_course ON student_courses (course_id);
CREATE INDEX idx_student_courses_student ON student_courses (student_id);
CREATE INDEX idx_app_users_email ON app_users (LOWER(email));
