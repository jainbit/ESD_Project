package com.esd.timetable.dto;

import java.util.List;

public record FacultyTimetableResponse(
        FacultySummaryDto faculty,
        int totalCourses,
        int totalWeeklySlots,
        int totalEnrolledSeats,
        List<String> availableTerms,
        List<Integer> availableYears,
        List<TimetableCourseDto> courses,
        List<ScheduleSlotDto> slots
) {}
