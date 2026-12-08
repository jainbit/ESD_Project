-- =============================================================================
-- Deliverable #2c: Implementation Design — INSERT Seed Data Script
-- Problem Statement 3.4: Faculty Display TimeTable (Academic ERP)
-- Note: Update the ADMIN and FACULTY emails in employees/app_users below to
--       match your two Google accounts used for OAuth login verification.
-- =============================================================================

-- 1. Departments
INSERT INTO departments (department_id, name, capacity) VALUES
    (1, 'Computer Science & Engineering', 40),
    (2, 'Electronics & Communication', 30),
    (3, 'Administration', 20);

-- 2. Employees (3 Faculty + 1 Admin)
INSERT INTO employees (employee_id, first_name, last_name, email, title, photograph_path, department) VALUES
    (1, 'Muralidhara', 'V N', 'harshjaintech@gmail.com', 'Professor', '/images/faculty/muralidhara.png', 1),
    (2, 'Badrinath', 'Ramamurthy', 'badrinath.erp@example.com', 'Professor', '/images/faculty/badrinath.png', 1),
    (3, 'Nanditha', 'Rao', 'nanditha.erp@example.com', 'Associate Professor', '/images/faculty/nanditha.png', 2),
    (4, 'Harsh', 'Jain', 'hjain3341@gmail.com', 'ERP Administrator', '/images/staff/admin.png', 3);

-- 3. App Users (RBAC: Separate email accounts for ADMIN and FACULTY roles)
INSERT INTO app_users (user_id, email, full_name, role, employee_id, is_active) VALUES
    (1, 'hjain3341@gmail.com', 'Harsh Jain (Admin)', 'ADMIN', 4, TRUE),
    (2, 'harshjaintech@gmail.com', 'Dr. Muralidhara V N', 'FACULTY', 1, TRUE),
    (3, 'badrinath.erp@example.com', 'Dr. Badrinath Ramamurthy', 'FACULTY', 2, TRUE),
    (4, 'nanditha.erp@example.com', 'Dr. Nanditha Rao', 'FACULTY', 3, TRUE);

-- 4. Domains
INSERT INTO domains (domain_id, program, batch, capacity, qualification) VALUES
    (1, 'M.Tech CSE', '2025-2027', 160, 'B.E./B.Tech'),
    (2, 'iM.Tech CSE', '2022-2027', 120, '10+2'),
    (3, 'M.Tech ECE', '2025-2027', 60, 'B.E./B.Tech');

-- 5. Specialisations
INSERT INTO specialisation (specialisation_id, code, name, description, year, credits_required) VALUES
    (1, 'TS', 'Theory & Systems', 'Core systems, distributed computing, compilers, and enterprise engineering', 2025, 20),
    (2, 'DS', 'Data Science & AI', 'Machine learning, statistical inference, and large-scale data analytics', 2025, 20),
    (3, 'NC', 'Networking & Communication', 'Computer networks, wireless systems, and cloud infrastructure', 2025, 20),
    (4, 'VLSI', 'VLSI & Embedded Systems', 'Digital IC design, SoC architecture, and embedded firmware', 2025, 20);

-- 6. Courses
INSERT INTO courses (course_id, course_code, name, description, year, term, faculty, credits, capacity) VALUES
    (1, 'CS511', 'Enterprise Software Development', 'Full-stack enterprise architecture, REST APIs, ORM, security, and testing', 2026, 'Term 1', 'Dr. Muralidhara V N', 4, 120),
    (2, 'CS512', 'Distributed Systems', 'Consensus protocols, replication, fault tolerance, and distributed storage', 2026, 'Term 1', 'Dr. Muralidhara V N', 4, 90),
    (3, 'CS513', 'Machine Learning Foundations', 'Supervised and unsupervised learning, optimization, and generalization', 2026, 'Term 1', 'Dr. Muralidhara V N', 4, 100),
    (4, 'CS514', 'Cloud Native Architecture', 'Containers, orchestration, observability, and resilient microservices', 2026, 'Term 2', 'Dr. Muralidhara V N', 4, 80),
    (5, 'CS521', 'Algorithms & Complexity', 'Graph algorithms, randomized techniques, NP-completeness, and approximation', 2026, 'Term 1', 'Dr. Badrinath Ramamurthy', 4, 120),
    (6, 'EC501', 'Digital VLSI Design', 'CMOS logic, static timing analysis, RTL synthesis, and physical design', 2026, 'Term 1', 'Dr. Nanditha Rao', 4, 60);

-- 7. Specialisation_Course
INSERT INTO specialisation_course (id, specialisation_id, course_id) VALUES
    (1, 1, 1), -- CS511 -> Theory & Systems
    (2, 1, 2), -- CS512 -> Theory & Systems
    (3, 3, 2), -- CS512 -> Networking & Communication
    (4, 2, 3), -- CS513 -> Data Science & AI
    (5, 1, 4), -- CS514 -> Theory & Systems
    (6, 1, 5), -- CS521 -> Theory & Systems
    (7, 4, 6); -- EC501 -> VLSI & Embedded Systems

-- 8. Faculty_Courses
INSERT INTO faculty_courses (id, faculty, course_id) VALUES
    (1, 1, 1), -- Dr. Muralidhara -> CS511
    (2, 1, 2), -- Dr. Muralidhara -> CS512
    (3, 1, 3), -- Dr. Muralidhara -> CS513
    (4, 1, 4), -- Dr. Muralidhara -> CS514
    (5, 2, 5), -- Dr. Badrinath -> CS521
    (6, 3, 6); -- Dr. Nanditha  -> EC501

-- 9. Course_Schedule
INSERT INTO course_schedule (id, course_id, time, day, room, building) VALUES
    (1,  1, '09:30 - 11:00', 'MONDAY',    'R-101', 'Ramanujan Block'),
    (2,  1, '09:30 - 11:00', 'WEDNESDAY', 'R-101', 'Ramanujan Block'),
    (3,  2, '11:15 - 12:45', 'TUESDAY',   'A-204', 'Aryabhatta Block'),
    (4,  2, '11:15 - 12:45', 'THURSDAY',  'A-204', 'Aryabhatta Block'),
    (5,  3, '14:00 - 15:30', 'MONDAY',    'B-105', 'Bhaskara Block'),
    (6,  3, '14:00 - 15:30', 'FRIDAY',    'B-105', 'Bhaskara Block'),
    (7,  4, '15:45 - 17:15', 'WEDNESDAY', 'R-202', 'Ramanujan Block'),
    (8,  5, '09:30 - 11:00', 'TUESDAY',   'R-103', 'Ramanujan Block'),
    (9,  5, '09:30 - 11:00', 'THURSDAY',  'R-103', 'Ramanujan Block'),
    (10, 6, '11:15 - 12:45', 'MONDAY',    'V-101', 'Visvesvaraya Block');

-- 10. Students
INSERT INTO students (student_id, roll_number, first_name, last_name, email, photograph_path, cgpa, total_credits, graduation_year, domain, specialisation) VALUES
    (1,  'MT2025001', 'Aarav',   'Sharma',      'arav.sharma@iiitb.ac.in',   '/images/students/mt2025001.png', 9.12, 24, 2027, 1, 1),
    (2,  'MT2025002', 'Diya',    'Patel',       'diya.patel@iiitb.ac.in',     '/images/students/mt2025002.png', 8.85, 24, 2027, 1, 1),
    (3,  'MT2025003', 'Rohan',   'Kulkarni',    'rohan.kulkarni@iiitb.ac.in', '/images/students/mt2025003.png', 8.40, 20, 2027, 1, 2),
    (4,  'MT2025004', 'Ananya',  'Iyer',        'ananya.iyer@iiitb.ac.in',    '/images/students/mt2025004.png', 9.45, 24, 2027, 1, 2),
    (5,  'MT2025005', 'Vikram',  'Reddy',       'vikram.reddy@iiitb.ac.in',   '/images/students/mt2025005.png', 7.95, 20, 2027, 1, 3),
    (6,  'MT2025006', 'Meera',   'Nair',        'meera.nair@iiitb.ac.in',     '/images/students/mt2025006.png', 8.70, 24, 2027, 1, 1),
    (7,  'IMT2022001','Kabir',   'Verma',       'kabir.verma@iiitb.ac.in',    '/images/students/imt2022001.png',8.60, 128,2027, 2, 1),
    (8,  'IMT2022002','Sneha',   'Menon',       'sneha.menon@iiitb.ac.in',    '/images/students/imt2022002.png',9.20, 132,2027, 2, 2),
    (9,  'IMT2022003','Aditya',  'Deshmukh',    'aditya.deshmukh@iiitb.ac.in','/images/students/imt2022003.png',8.15, 124,2027, 2, 3),
    (10, 'IMT2022004','Priya',   'Krishnan',    'priya.krishnan@iiitb.ac.in', '/images/students/imt2022004.png',8.92, 128,2027, 2, 1),
    (11, 'MT2025101', 'Siddharth','Joshi',      'siddharth.joshi@iiitb.ac.in','/images/students/mt2025101.png',8.55, 20, 2027, 3, 4),
    (12, 'MT2025102', 'Kavya',   'Subramanian', 'kavya.s@iiitb.ac.in',        '/images/students/mt2025102.png', 9.05, 24, 2027, 3, 4);

-- 11. Student_Courses (Note: Course 4 'CS514' intentionally has 0 students for empty-state verification)
INSERT INTO student_courses (id, student_id, course_id, comments) VALUES
    (1,  1,  1, 'Core TS enrollment'),
    (2,  2,  1, 'Core TS enrollment'),
    (3,  6,  1, 'Core TS enrollment'),
    (4,  7,  1, 'iMTech elective'),
    (5,  10, 1, 'Core TS enrollment'),
    (6,  1,  2, 'Systems track'),
    (7,  5,  2, 'Networking track'),
    (8,  6,  2, 'Systems track'),
    (9,  9,  2, 'Networking elective'),
    (10, 3,  3, 'DS core'),
    (11, 4,  3, 'DS core'),
    (12, 8,  3, 'DS specialization'),
    (13, 1,  5, 'Algorithms audit/credit'),
    (14, 2,  5, 'Core algorithms'),
    (15, 3,  5, 'Core algorithms'),
    (16, 11, 6, 'VLSI core'),
    (17, 12, 6, 'VLSI core');

-- Sync PostgreSQL sequences so subsequent inserts do not collide on primary keys
SELECT setval(pg_get_serial_sequence('departments', 'department_id'), COALESCE((SELECT MAX(department_id) FROM departments), 1));
SELECT setval(pg_get_serial_sequence('employees', 'employee_id'), COALESCE((SELECT MAX(employee_id) FROM employees), 1));
SELECT setval(pg_get_serial_sequence('app_users', 'user_id'), COALESCE((SELECT MAX(user_id) FROM app_users), 1));
SELECT setval(pg_get_serial_sequence('domains', 'domain_id'), COALESCE((SELECT MAX(domain_id) FROM domains), 1));
SELECT setval(pg_get_serial_sequence('specialisation', 'specialisation_id'), COALESCE((SELECT MAX(specialisation_id) FROM specialisation), 1));
SELECT setval(pg_get_serial_sequence('courses', 'course_id'), COALESCE((SELECT MAX(course_id) FROM courses), 1));
SELECT setval(pg_get_serial_sequence('specialisation_course', 'id'), COALESCE((SELECT MAX(id) FROM specialisation_course), 1));
SELECT setval(pg_get_serial_sequence('faculty_courses', 'id'), COALESCE((SELECT MAX(id) FROM faculty_courses), 1));
SELECT setval(pg_get_serial_sequence('course_schedule', 'id'), COALESCE((SELECT MAX(id) FROM course_schedule), 1));
SELECT setval(pg_get_serial_sequence('students', 'student_id'), COALESCE((SELECT MAX(student_id) FROM students), 1));
SELECT setval(pg_get_serial_sequence('student_courses', 'id'), COALESCE((SELECT MAX(id) FROM student_courses), 1));
