package com.esd.timetable.controller;

import com.esd.timetable.dto.CourseStudentsResponse;
import com.esd.timetable.dto.FacultyTimetableResponse;
import com.esd.timetable.security.AuthenticatedUser;
import com.esd.timetable.service.FacultyTimetableService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/faculty")
@PreAuthorize("hasRole('FACULTY')")
public class FacultyTimetableController {

    private final FacultyTimetableService facultyTimetableService;

    public FacultyTimetableController(FacultyTimetableService facultyTimetableService) {
        this.facultyTimetableService = facultyTimetableService;
    }

    @GetMapping("/timetable")
    public ResponseEntity<FacultyTimetableResponse> getMyTimetable(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestParam(required = false) String term,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String day,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(
                facultyTimetableService.getMyTimetable(principal, term, year, day, search)
        );
    }

    @GetMapping("/courses/{courseId}/students")
    public ResponseEntity<CourseStudentsResponse> getCourseStudents(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable Long courseId,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(
                facultyTimetableService.getEnrolledStudentsForCourse(principal, courseId, search)
        );
    }
}
