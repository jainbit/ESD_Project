package com.esd.timetable.dto;

public record CourseOptionDto(
        Long courseId,
        String courseCode,
        String courseName,
        String term,
        Integer year,
        Integer credits,
        Integer capacity,
        Integer enrolledCount,
        String assignedFacultyNames
) {}
