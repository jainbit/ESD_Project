package com.esd.timetable.dto;

public record FacultySummaryDto(
        Long employeeId,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String title,
        String photographPath,
        String departmentName
) {}
