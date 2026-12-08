package com.esd.timetable.dto;

public record UserProfileDto(
        Long userId,
        String email,
        String fullName,
        String role,
        boolean active,
        Long employeeId,
        String title,
        String departmentName,
        String photographPath
) {}
