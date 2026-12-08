package com.esd.timetable.dto;

import java.util.List;

public record TimetableCourseDto(
        Long courseId,
        String courseCode,
        String courseName,
        String description,
        Integer year,
        String term,
        Integer credits,
        Integer capacity,
        Integer enrolledCount,
        String facultyName,
        List<SpecialisationDto> specialisations,
        List<ScheduleSlotDto> schedules
) {}
