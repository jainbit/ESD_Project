package com.esd.timetable.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record UpdateUserRoleRequest(
        @Pattern(regexp = "^(?i)(ADMIN|FACULTY)$", message = "Role must be ADMIN or FACULTY")
        String role,

        @NotNull(message = "Active flag is required")
        Boolean active
) {}
