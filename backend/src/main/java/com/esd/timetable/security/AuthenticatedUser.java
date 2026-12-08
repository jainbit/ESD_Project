package com.esd.timetable.security;

import com.esd.timetable.entity.Role;

public record AuthenticatedUser(
        Long userId,
        String email,
        String fullName,
        Role role,
        Long employeeId
) {}
