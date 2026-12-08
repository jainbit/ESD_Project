package com.esd.timetable.service;

import com.esd.timetable.dto.*;
import com.esd.timetable.entity.*;
import com.esd.timetable.exception.BadRequestException;
import com.esd.timetable.repository.*;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class TimetableAssemblyHelper {

    private final FacultyCourseRepository facultyCourseRepository;
    private final CourseScheduleRepository courseScheduleRepository;
    private final SpecialisationCourseRepository specialisationCourseRepository;
    private final StudentCourseRepository studentCourseRepository;

    public TimetableAssemblyHelper(
            FacultyCourseRepository facultyCourseRepository,
            CourseScheduleRepository courseScheduleRepository,
            SpecialisationCourseRepository specialisationCourseRepository,
            StudentCourseRepository studentCourseRepository) {
        this.facultyCourseRepository = facultyCourseRepository;
        this.courseScheduleRepository = courseScheduleRepository;
        this.specialisationCourseRepository = specialisationCourseRepository;
        this.studentCourseRepository = studentCourseRepository;
    }

    public FacultySummaryDto toFacultySummary(Employee emp) {
        return new FacultySummaryDto(
                emp.getEmployeeId(),
                emp.getFirstName(),
                emp.getLastName(),
                emp.getFirstName() + " " + emp.getLastName(),
                emp.getEmail(),
                emp.getTitle(),
                emp.getPhotographPath(),
                emp.getDepartment() != null ? emp.getDepartment().getName() : null
        );
    }

    public DayOfWeekSlot parseDayFilter(String day) {
        if (day == null || day.isBlank()) {
            return null;
        }
        try {
            return DayOfWeekSlot.valueOf(day.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("INVALID_DAY",
                    "Invalid day '" + day + "'. Allowed values: MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY.");
        }
    }

    public void validateYearFilter(Integer year) {
        if (year != null && (year < 2000 || year > 2100)) {
            throw new BadRequestException("INVALID_YEAR",
                    "Year filter must be between 2000 and 2100.");
        }
    }

    public FacultyTimetableResponse buildFacultyTimetable(
            Employee faculty, String termFilter, Integer yearFilter, String dayFilterRaw, String search) {

        DayOfWeekSlot dayFilter = parseDayFilter(dayFilterRaw);
        validateYearFilter(yearFilter);

        List<FacultyCourse> mappings = facultyCourseRepository.findByFacultyEmployeeIdWithCourse(faculty.getEmployeeId());
        List<Course> allTaughtCourses = mappings.stream().map(FacultyCourse::getCourse).toList();

        List<String> availableTerms = allTaughtCourses.stream()
                .map(Course::getTerm)
                .distinct()
                .sorted()
                .toList();
        List<Integer> availableYears = allTaughtCourses.stream()
                .map(Course::getYear)
                .distinct()
                .sorted(Comparator.reverseOrder())
                .toList();

        String normalizedSearch = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        List<Course> filteredCourses = allTaughtCourses.stream()
                .filter(c -> termFilter == null || termFilter.isBlank() || c.getTerm().equalsIgnoreCase(termFilter.trim()))
                .filter(c -> yearFilter == null || Objects.equals(c.getYear(), yearFilter))
                .filter(c -> normalizedSearch.isEmpty()
                        || c.getCourseCode().toLowerCase(Locale.ROOT).contains(normalizedSearch)
                        || c.getName().toLowerCase(Locale.ROOT).contains(normalizedSearch))
                .toList();

        if (filteredCourses.isEmpty()) {
            return new FacultyTimetableResponse(
                    toFacultySummary(faculty),
                    0, 0, 0,
                    availableTerms,
                    availableYears,
                    List.of(),
                    List.of()
            );
        }

        List<Long> courseIds = filteredCourses.stream().map(Course::getCourseId).toList();
        Map<Long, List<SpecialisationDto>> specsByCourse = loadSpecsByCourse(courseIds);
        Map<Long, Integer> enrollmentCountByCourse = loadEnrollmentCounts(courseIds);
        Map<Long, List<CourseSchedule>> schedulesByCourse = courseScheduleRepository.findByCourseIdIn(courseIds)
                .stream()
                .filter(cs -> dayFilter == null || cs.getDay() == dayFilter)
                .collect(Collectors.groupingBy(cs -> cs.getCourse().getCourseId()));

        List<ScheduleSlotDto> allSlots = new ArrayList<>();
        List<TimetableCourseDto> courseDtos = new ArrayList<>();
        int totalEnrolledSeats = 0;

        for (Course course : filteredCourses) {
            List<SpecialisationDto> specs = specsByCourse.getOrDefault(course.getCourseId(), List.of());
            int enrolled = enrollmentCountByCourse.getOrDefault(course.getCourseId(), 0);
            List<CourseSchedule> rawSchedules = schedulesByCourse.getOrDefault(course.getCourseId(), List.of());

            // If day filter is active, hide courses that have no sessions on that day
            if (dayFilter != null && rawSchedules.isEmpty()) {
                continue;
            }

            totalEnrolledSeats += enrolled;

            List<ScheduleSlotDto> slotDtos = rawSchedules.stream()
                    .sorted(Comparator.comparingInt((CourseSchedule cs) -> cs.getDay().getOrder())
                            .thenComparingInt(cs -> TimeSlotParser.startMinutes(cs.getTime())))
                    .map(cs -> toScheduleSlotDto(cs, course, enrolled, specs))
                    .toList();

            allSlots.addAll(slotDtos);
            courseDtos.add(new TimetableCourseDto(
                    course.getCourseId(),
                    course.getCourseCode(),
                    course.getName(),
                    course.getDescription(),
                    course.getYear(),
                    course.getTerm(),
                    course.getCredits(),
                    course.getCapacity(),
                    enrolled,
                    course.getFaculty(),
                    specs,
                    slotDtos
            ));
        }

        allSlots.sort(Comparator.comparingInt((ScheduleSlotDto s) -> DayOfWeekSlot.valueOf(s.day()).getOrder())
                .thenComparingInt(s -> TimeSlotParser.startMinutes(s.time()))
                .thenComparing(ScheduleSlotDto::courseCode));

        return new FacultyTimetableResponse(
                toFacultySummary(faculty),
                courseDtos.size(),
                allSlots.size(),
                totalEnrolledSeats,
                availableTerms,
                availableYears,
                courseDtos,
                allSlots
        );
    }

    public CourseStudentsResponse buildCourseStudents(Course course, String search) {
        List<Long> ids = List.of(course.getCourseId());
        List<SpecialisationDto> specs = loadSpecsByCourse(ids).getOrDefault(course.getCourseId(), List.of());
        List<StudentCourse> enrollments = studentCourseRepository.findEnrolledStudentsByCourseId(course.getCourseId());
        int totalEnrolled = enrollments.size();

        List<ScheduleSlotDto> slots = courseScheduleRepository.findByCourseCourseId(course.getCourseId()).stream()
                .sorted(Comparator.comparingInt((CourseSchedule cs) -> cs.getDay().getOrder())
                        .thenComparingInt(cs -> TimeSlotParser.startMinutes(cs.getTime())))
                .map(cs -> toScheduleSlotDto(cs, course, totalEnrolled, specs))
                .toList();

        TimetableCourseDto courseDto = new TimetableCourseDto(
                course.getCourseId(),
                course.getCourseCode(),
                course.getName(),
                course.getDescription(),
                course.getYear(),
                course.getTerm(),
                course.getCredits(),
                course.getCapacity(),
                totalEnrolled,
                course.getFaculty(),
                specs,
                slots
        );

        String normalizedSearch = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        List<EnrolledStudentDto> studentDtos = enrollments.stream()
                .map(this::toEnrolledStudentDto)
                .filter(s -> normalizedSearch.isEmpty()
                        || s.rollNumber().toLowerCase(Locale.ROOT).contains(normalizedSearch)
                        || s.fullName().toLowerCase(Locale.ROOT).contains(normalizedSearch)
                        || s.email().toLowerCase(Locale.ROOT).contains(normalizedSearch)
                        || (s.specialisationName() != null && s.specialisationName().toLowerCase(Locale.ROOT).contains(normalizedSearch)))
                .toList();

        return new CourseStudentsResponse(courseDto, totalEnrolled, studentDtos);
    }

    public EnrolledStudentDto toEnrolledStudentDto(StudentCourse sc) {
        return toEnrolledStudentDto(sc.getStudent(), sc.getComments());
    }

    public EnrolledStudentDto toEnrolledStudentDto(Student s, String comments) {
        return new EnrolledStudentDto(
                s.getStudentId(),
                s.getRollNumber(),
                s.getFirstName(),
                s.getLastName(),
                s.getFirstName() + " " + s.getLastName(),
                s.getEmail(),
                s.getPhotographPath(),
                s.getCgpa(),
                s.getTotalCredits(),
                s.getGraduationYear(),
                s.getDomain() != null ? s.getDomain().getProgram() : null,
                s.getDomain() != null ? s.getDomain().getBatch() : null,
                s.getSpecialisation() != null ? s.getSpecialisation().getCode() : null,
                s.getSpecialisation() != null ? s.getSpecialisation().getName() : null,
                comments
        );
    }

    public ScheduleSlotDto toScheduleSlotDto(CourseSchedule cs, Course course, int enrolledCount, List<SpecialisationDto> specs) {
        return new ScheduleSlotDto(
                cs.getId(),
                course.getCourseId(),
                course.getCourseCode(),
                course.getName(),
                course.getTerm(),
                course.getYear(),
                cs.getDay().name(),
                cs.getTime(),
                cs.getRoom(),
                cs.getBuilding(),
                course.getCredits(),
                enrolledCount,
                course.getCapacity(),
                specs
        );
    }

    public Map<Long, List<SpecialisationDto>> loadSpecsByCourse(Collection<Long> courseIds) {
        if (courseIds.isEmpty()) {
            return Map.of();
        }
        return specialisationCourseRepository.findByCourseIdIn(courseIds).stream()
                .collect(Collectors.groupingBy(
                        sc -> sc.getCourse().getCourseId(),
                        Collectors.mapping(
                                sc -> new SpecialisationDto(
                                        sc.getSpecialisation().getSpecialisationId(),
                                        sc.getSpecialisation().getCode(),
                                        sc.getSpecialisation().getName()),
                                Collectors.toList()
                        )
                ));
    }

    public Map<Long, Integer> loadEnrollmentCounts(Collection<Long> courseIds) {
        if (courseIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, Integer> counts = new HashMap<>();
        for (Object[] row : studentCourseRepository.countEnrollmentsByCourseIds(courseIds)) {
            Long cId = ((Number) row[0]).longValue();
            int count = ((Number) row[1]).intValue();
            counts.put(cId, count);
        }
        return counts;
    }
}
