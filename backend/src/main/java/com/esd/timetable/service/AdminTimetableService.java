package com.esd.timetable.service;

import com.esd.timetable.dto.*;
import com.esd.timetable.entity.*;
import com.esd.timetable.exception.BadRequestException;
import com.esd.timetable.exception.ConflictException;
import com.esd.timetable.exception.ResourceNotFoundException;
import com.esd.timetable.repository.*;
import com.esd.timetable.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminTimetableService {

    private final EmployeeRepository employeeRepository;
    private final CourseRepository courseRepository;
    private final CourseScheduleRepository courseScheduleRepository;
    private final FacultyCourseRepository facultyCourseRepository;
    private final StudentRepository studentRepository;
    private final StudentCourseRepository studentCourseRepository;
    private final AppUserRepository appUserRepository;
    private final TimetableAssemblyHelper timetableHelper;
    private final AuthService authService;

    public AdminTimetableService(
            EmployeeRepository employeeRepository,
            CourseRepository courseRepository,
            CourseScheduleRepository courseScheduleRepository,
            FacultyCourseRepository facultyCourseRepository,
            StudentRepository studentRepository,
            StudentCourseRepository studentCourseRepository,
            AppUserRepository appUserRepository,
            TimetableAssemblyHelper timetableHelper,
            AuthService authService) {
        this.employeeRepository = employeeRepository;
        this.courseRepository = courseRepository;
        this.courseScheduleRepository = courseScheduleRepository;
        this.facultyCourseRepository = facultyCourseRepository;
        this.studentRepository = studentRepository;
        this.studentCourseRepository = studentCourseRepository;
        this.appUserRepository = appUserRepository;
        this.timetableHelper = timetableHelper;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public AdminOverviewResponse getOverview() {
        List<Employee> faculties = employeeRepository.findAllTeachingFaculty();
        List<Course> courses = courseRepository.findAllByOrderByCourseCodeAsc();
        List<CourseSchedule> schedules = courseScheduleRepository.findAllWithCourse();
        List<Student> students = studentRepository.findAllWithDomainAndSpecialisation();
        List<AppUser> users = appUserRepository.findAllWithEmployee();

        List<Long> courseIds = courses.stream().map(Course::getCourseId).toList();
        Map<Long, Integer> counts = timetableHelper.loadEnrollmentCounts(courseIds);
        Map<Long, String> facultyNamesByCourse = new HashMap<>();
        for (Long cId : courseIds) {
            String names = facultyCourseRepository.findByCourseIdWithFaculty(cId).stream()
                    .map(fc -> fc.getFaculty().getFirstName() + " " + fc.getFaculty().getLastName())
                    .collect(Collectors.joining(", "));
            facultyNamesByCourse.put(cId, names);
        }

        List<FacultySummaryDto> facultyDtos = faculties.stream()
                .map(timetableHelper::toFacultySummary)
                .toList();

        List<CourseOptionDto> courseDtos = courses.stream()
                .map(c -> new CourseOptionDto(
                        c.getCourseId(),
                        c.getCourseCode(),
                        c.getName(),
                        c.getTerm(),
                        c.getYear(),
                        c.getCredits(),
                        c.getCapacity(),
                        counts.getOrDefault(c.getCourseId(), 0),
                        facultyNamesByCourse.getOrDefault(c.getCourseId(), c.getFaculty())
                ))
                .toList();

        List<EnrolledStudentDto> studentDtos = students.stream()
                .map(s -> timetableHelper.toEnrolledStudentDto(s, null))
                .toList();

        List<UserProfileDto> userDtos = users.stream()
                .map(authService::toUserProfileDto)
                .toList();

        return new AdminOverviewResponse(
                facultyDtos.size(),
                courseDtos.size(),
                schedules.size(),
                studentDtos.size(),
                facultyDtos,
                courseDtos,
                studentDtos,
                userDtos
        );
    }

    @Transactional(readOnly = true)
    public FacultyTimetableResponse getFacultyTimetable(
            Long employeeId, String term, Integer year, String day, String search) {
        if (employeeId == null || employeeId <= 0) {
            throw new BadRequestException("INVALID_EMPLOYEE_ID", "Employee ID must be positive.");
        }
        Employee faculty = employeeRepository.findByIdWithDepartment(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("FACULTY_NOT_FOUND",
                        "Faculty with ID " + employeeId + " was not found."));
        return timetableHelper.buildFacultyTimetable(faculty, term, year, day, search);
    }

    @Transactional(readOnly = true)
    public CourseStudentsResponse getCourseStudents(Long courseId, String search) {
        if (courseId == null || courseId <= 0) {
            throw new BadRequestException("INVALID_COURSE_ID", "Course ID must be positive.");
        }
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_NOT_FOUND",
                        "Course with ID " + courseId + " was not found."));
        return timetableHelper.buildCourseStudents(course, search);
    }

    @Transactional
    public ScheduleSlotDto createSchedule(CreateScheduleRequest req) {
        DayOfWeekSlot day = timetableHelper.parseDayFilter(req.day());
        TimeSlotParser.TimeRange newRange = TimeSlotParser.parse(req.time());
        String normalizedTime = newRange.formatted();
        String room = req.room().trim();
        String building = req.building().trim();

        Course course = courseRepository.findById(req.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_NOT_FOUND",
                        "Course with ID " + req.courseId() + " was not found."));

        // 1. Check room-time overlap
        List<CourseSchedule> sameRoomSchedules = courseScheduleRepository
                .findByDayAndRoomIgnoreCaseAndBuildingIgnoreCase(day, room, building);
        for (CourseSchedule existing : sameRoomSchedules) {
            if (TimeSlotParser.overlaps(existing.getTime(), normalizedTime)) {
                throw new ConflictException("ROOM_SCHEDULE_CONFLICT",
                        String.format("Room %s (%s) is already booked on %s during %s for %s.",
                                room, building, day.name(), existing.getTime(), existing.getCourse().getCourseCode()));
            }
        }

        // 2. Check faculty-time overlap for all instructors teaching this course
        List<FacultyCourse> courseInstructors = facultyCourseRepository.findByCourseIdWithFaculty(course.getCourseId());
        for (FacultyCourse fc : courseInstructors) {
            Employee instructor = fc.getFaculty();
            List<Long> instructorCourseIds = facultyCourseRepository
                    .findByFacultyEmployeeIdWithCourse(instructor.getEmployeeId())
                    .stream()
                    .map(m -> m.getCourse().getCourseId())
                    .toList();
            if (!instructorCourseIds.isEmpty()) {
                List<CourseSchedule> instructorDaySlots = courseScheduleRepository
                        .findByCourseIdsAndDay(instructorCourseIds, day);
                for (CourseSchedule existing : instructorDaySlots) {
                    if (TimeSlotParser.overlaps(existing.getTime(), normalizedTime)) {
                        throw new ConflictException("FACULTY_SCHEDULE_CONFLICT",
                                String.format("Faculty %s %s already teaches %s on %s during %s.",
                                        instructor.getFirstName(), instructor.getLastName(),
                                        existing.getCourse().getCourseCode(), day.name(), existing.getTime()));
                    }
                }
            }
        }

        CourseSchedule schedule = new CourseSchedule();
        schedule.setCourse(course);
        schedule.setDay(day);
        schedule.setTime(normalizedTime);
        schedule.setRoom(room);
        schedule.setBuilding(building);

        CourseSchedule saved = courseScheduleRepository.save(schedule);
        int enrolled = (int) studentCourseRepository.countByCourseCourseId(course.getCourseId());
        List<SpecialisationDto> specs = timetableHelper
                .loadSpecsByCourse(List.of(course.getCourseId()))
                .getOrDefault(course.getCourseId(), List.of());

        return timetableHelper.toScheduleSlotDto(saved, course, enrolled, specs);
    }

    @Transactional
    public void deleteSchedule(Long scheduleId) {
        if (scheduleId == null || scheduleId <= 0) {
            throw new BadRequestException("INVALID_SCHEDULE_ID", "Schedule ID must be positive.");
        }
        CourseSchedule schedule = courseScheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("SCHEDULE_NOT_FOUND",
                        "Schedule slot with ID " + scheduleId + " was not found."));
        courseScheduleRepository.delete(schedule);
    }

    @Transactional
    public void assignFacultyToCourse(AssignFacultyCourseRequest req) {
        Employee faculty = employeeRepository.findByIdWithDepartment(req.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException("FACULTY_NOT_FOUND",
                        "Employee with ID " + req.employeeId() + " was not found."));
        Course course = courseRepository.findById(req.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_NOT_FOUND",
                        "Course with ID " + req.courseId() + " was not found."));

        if (facultyCourseRepository.existsByFacultyEmployeeIdAndCourseCourseId(
                faculty.getEmployeeId(), course.getCourseId())) {
            throw new ConflictException("DUPLICATE_FACULTY_COURSE",
                    faculty.getFirstName() + " " + faculty.getLastName()
                            + " is already assigned to " + course.getCourseCode() + ".");
        }

        // Verify no schedule overlap between new course and faculty's existing courses
        List<CourseSchedule> newCourseSlots = courseScheduleRepository.findByCourseCourseId(course.getCourseId());
        if (!newCourseSlots.isEmpty()) {
            List<Long> existingCourseIds = facultyCourseRepository
                    .findByFacultyEmployeeIdWithCourse(faculty.getEmployeeId())
                    .stream()
                    .map(fc -> fc.getCourse().getCourseId())
                    .toList();
            if (!existingCourseIds.isEmpty()) {
                List<CourseSchedule> existingSlots = courseScheduleRepository.findByCourseIdIn(existingCourseIds);
                for (CourseSchedule incoming : newCourseSlots) {
                    for (CourseSchedule existing : existingSlots) {
                        if (incoming.getDay() == existing.getDay()
                                && TimeSlotParser.overlaps(incoming.getTime(), existing.getTime())) {
                            throw new ConflictException("FACULTY_SCHEDULE_CONFLICT",
                                    String.format("Time clash on %s (%s) with faculty's existing course %s (%s).",
                                            incoming.getDay(), incoming.getTime(),
                                            existing.getCourse().getCourseCode(), existing.getTime()));
                        }
                    }
                }
            }
        }

        facultyCourseRepository.save(new FacultyCourse(faculty, course));
    }

    @Transactional
    public void unassignFacultyFromCourse(Long employeeId, Long courseId) {
        FacultyCourse mapping = facultyCourseRepository
                .findByFacultyEmployeeIdAndCourseCourseId(employeeId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("FACULTY_COURSE_NOT_FOUND",
                        "No assignment found between employee " + employeeId + " and course " + courseId + "."));
        facultyCourseRepository.delete(mapping);
    }

    @Transactional
    public EnrolledStudentDto enrollStudent(EnrollStudentRequest req) {
        Student student = studentRepository.findById(req.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("STUDENT_NOT_FOUND",
                        "Student with ID " + req.studentId() + " was not found."));
        Course course = courseRepository.findById(req.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_NOT_FOUND",
                        "Course with ID " + req.courseId() + " was not found."));

        if (studentCourseRepository.existsByStudentStudentIdAndCourseCourseId(
                student.getStudentId(), course.getCourseId())) {
            throw new ConflictException("DUPLICATE_ENROLLMENT",
                    student.getRollNumber() + " is already enrolled in " + course.getCourseCode() + ".");
        }

        long currentCount = studentCourseRepository.countByCourseCourseId(course.getCourseId());
        if (currentCount >= course.getCapacity()) {
            throw new ConflictException("COURSE_CAPACITY_EXCEEDED",
                    "Course " + course.getCourseCode() + " has reached its maximum capacity of " + course.getCapacity() + ".");
        }

        StudentCourse saved = studentCourseRepository.save(
                new StudentCourse(student, course, req.comments() != null ? req.comments().trim() : null));
        return timetableHelper.toEnrolledStudentDto(saved);
    }

    @Transactional
    public void unenrollStudent(Long studentId, Long courseId) {
        StudentCourse sc = studentCourseRepository
                .findByStudentStudentIdAndCourseCourseId(studentId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("ENROLLMENT_NOT_FOUND",
                        "Student " + studentId + " is not enrolled in course " + courseId + "."));
        studentCourseRepository.delete(sc);
    }

    @Transactional
    public UserProfileDto updateUserRole(Long userId, UpdateUserRoleRequest req, AuthenticatedUser currentUser) {
        AppUser target = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND",
                        "User with ID " + userId + " was not found."));

        if (Objects.equals(target.getUserId(), currentUser.userId()) && Boolean.FALSE.equals(req.active())) {
            throw new ConflictException("SELF_DEACTIVATION_FORBIDDEN",
                    "Administrators cannot deactivate their own account.");
        }

        if (req.role() != null && !req.role().isBlank()) {
            Role newRole = Role.valueOf(req.role().trim().toUpperCase(Locale.ROOT));
            if (Objects.equals(target.getUserId(), currentUser.userId()) && newRole != Role.ADMIN) {
                throw new ConflictException("SELF_DEMOTION_FORBIDDEN",
                        "Administrators cannot demote their own role.");
            }
            target.setRole(newRole);
        }
        target.setIsActive(req.active());
        AppUser saved = appUserRepository.save(target);
        return authService.toUserProfileDto(saved);
    }
}
