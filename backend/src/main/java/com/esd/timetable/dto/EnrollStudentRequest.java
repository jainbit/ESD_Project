package com.esd.timetable.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record EnrollStudentRequest(
        @NotNull(message = "Student ID is required")
        @Positive(message = "Student ID must be positive")
        Long studentId,

        @NotNull(message = "Course ID is required")
        @Positive(message = "Course ID must be positive")
        Long courseId,

        @Size(max = 250, message = "Comments must not exceed 250 characters")
        String comments
) {}
