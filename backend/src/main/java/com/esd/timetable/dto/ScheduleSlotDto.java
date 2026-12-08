package com.esd.timetable.dto;

public record ScheduleSlotDto(
        Long scheduleId,
        Long courseId,
        String courseCode,
        String courseName,
        String term,
        Integer year,
        String day,
        String time,
        String room,
        String building,
        Integer credits,
        Integer enrolledCount,
        Integer capacity,
        java.util.List<SpecialisationDto> specialisations
) {}
