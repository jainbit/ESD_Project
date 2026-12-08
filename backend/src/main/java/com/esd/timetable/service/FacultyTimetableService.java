package com.esd.timetable.service;

import com.esd.timetable.dto.CourseStudentsResponse;
import com.esd.timetable.dto.FacultyTimetableResponse;
import com.esd.timetable.entity.Course;
import com.esd.timetable.entity.Employee;
import com.esd.timetable.exception.BadRequestException;
import com.esd.timetable.exception.ForbiddenOperationException;
import com.esd.timetable.exception.ResourceNotFoundException;
import com.esd.timetable.repository.CourseRepository;
import com.esd.timetable.repository.EmployeeRepository;
import com.esd.timetable.repository.FacultyCourseRepository;
import com.esd.timetable.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FacultyTimetableService {

    private final EmployeeRepository employeeRepository;
    private final CourseRepository courseRepository;
    private final FacultyCourseRepository facultyCourseRepository;
    private final TimetableAssemblyHelper timetableHelper;

    public FacultyTimetableService(
            EmployeeRepository employeeRepository,
            CourseRepository courseRepository,
            FacultyCourseRepository facultyCourseRepository,
            TimetableAssemblyHelper timetableHelper) {
        this.employeeRepository = employeeRepository;
        this.courseRepository = courseRepository;
        this.facultyCourseRepository = facultyCourseRepository;
        this.timetableHelper = timetableHelper;
    }

    @Transactional(readOnly = true)
    public FacultyTimetableResponse getMyTimetable(
            AuthenticatedUser principal, String term, Integer year, String day, String search) {
        Employee faculty = resolveFacultyEmployee(principal);
        return timetableHelper.buildFacultyTimetable(faculty, term, year, day, search);
    }

    @Transactional(readOnly = true)
    public CourseStudentsResponse getEnrolledStudentsForCourse(
            AuthenticatedUser principal, Long courseId, String search) {
        if (courseId == null || courseId <= 0) {
            throw new BadRequestException("INVALID_COURSE_ID", "Course ID must be a positive integer.");
        }
        Employee faculty = resolveFacultyEmployee(principal);
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_NOT_FOUND",
                        "Course with ID " + courseId + " does not exist."));

        boolean teachesCourse = facultyCourseRepository
                .existsByFacultyEmployeeIdAndCourseCourseId(faculty.getEmployeeId(), courseId);
        if (!teachesCourse) {
            throw new ForbiddenOperationException("COURSE_ACCESS_DENIED",
                    "Access denied: you are not assigned to teach course " + course.getCourseCode() + ".");
        }

        return timetableHelper.buildCourseStudents(course, search);
    }

    private Employee resolveFacultyEmployee(AuthenticatedUser principal) {
        if (principal.employeeId() == null) {
            throw new ForbiddenOperationException("FACULTY_PROFILE_MISSING",
                    "No faculty employee record is linked to your account.");
        }
        return employeeRepository.findByIdWithDepartment(principal.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException("FACULTY_NOT_FOUND",
                        "Faculty record with ID " + principal.employeeId() + " was not found."));
    }
}
