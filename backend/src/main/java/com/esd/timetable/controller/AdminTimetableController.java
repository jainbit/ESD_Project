package com.esd.timetable.controller;

import com.esd.timetable.dto.*;
import com.esd.timetable.security.AuthenticatedUser;
import com.esd.timetable.service.AdminTimetableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminTimetableController {

    private final AdminTimetableService adminTimetableService;

    public AdminTimetableController(AdminTimetableService adminTimetableService) {
        this.adminTimetableService = adminTimetableService;
    }

    @GetMapping("/overview")
    public ResponseEntity<AdminOverviewResponse> getOverview() {
        return ResponseEntity.ok(adminTimetableService.getOverview());
    }

    @GetMapping("/faculties/{employeeId}/timetable")
    public ResponseEntity<FacultyTimetableResponse> getFacultyTimetable(
            @PathVariable Long employeeId,
            @RequestParam(required = false) String term,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String day,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(
                adminTimetableService.getFacultyTimetable(employeeId, term, year, day, search)
        );
    }

    @GetMapping("/courses/{courseId}/students")
    public ResponseEntity<CourseStudentsResponse> getCourseStudents(
            @PathVariable Long courseId,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(adminTimetableService.getCourseStudents(courseId, search));
    }

    @PostMapping("/schedules")
    public ResponseEntity<ScheduleSlotDto> createSchedule(@Valid @RequestBody CreateScheduleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminTimetableService.createSchedule(request));
    }

    @DeleteMapping("/schedules/{scheduleId}")
    public ResponseEntity<Map<String, String>> deleteSchedule(@PathVariable Long scheduleId) {
        adminTimetableService.deleteSchedule(scheduleId);
        return ResponseEntity.ok(Map.of("message", "Schedule slot deleted successfully."));
    }

    @PostMapping("/faculty-courses")
    public ResponseEntity<Map<String, String>> assignFacultyToCourse(
            @Valid @RequestBody AssignFacultyCourseRequest request) {
        adminTimetableService.assignFacultyToCourse(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Faculty assigned to course successfully."));
    }

    @DeleteMapping("/faculty-courses")
    public ResponseEntity<Map<String, String>> unassignFacultyFromCourse(
            @RequestParam Long employeeId,
            @RequestParam Long courseId) {
        adminTimetableService.unassignFacultyFromCourse(employeeId, courseId);
        return ResponseEntity.ok(Map.of("message", "Faculty unassigned from course successfully."));
    }

    @PostMapping("/enrollments")
    public ResponseEntity<EnrolledStudentDto> enrollStudent(@Valid @RequestBody EnrollStudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminTimetableService.enrollStudent(request));
    }

    @DeleteMapping("/enrollments")
    public ResponseEntity<Map<String, String>> unenrollStudent(
            @RequestParam Long studentId,
            @RequestParam Long courseId) {
        adminTimetableService.unenrollStudent(studentId, courseId);
        return ResponseEntity.ok(Map.of("message", "Student unenrolled from course successfully."));
    }

    @PatchMapping("/users/{userId}")
    public ResponseEntity<UserProfileDto> updateUserRole(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRoleRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(adminTimetableService.updateUserRole(userId, request, currentUser));
    }
}
