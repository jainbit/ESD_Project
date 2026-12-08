package com.esd.timetable.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateScheduleRequest(
        @NotNull(message = "Course ID is required")
        @Positive(message = "Course ID must be positive")
        Long courseId,

        @NotBlank(message = "Day is required")
        @Pattern(
                regexp = "^(?i)(MONDAY|TUESDAY|WEDNESDAY|THURSDAY|FRIDAY|SATURDAY)$",
                message = "Day must be one of MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY"
        )
        String day,

        @NotBlank(message = "Time slot is required")
        @Pattern(
                regexp = "^([01]\\d|2[0-3]):[0-5]\\d\\s*-\\s*([01]\\d|2[0-3]):[0-5]\\d$",
                message = "Time must follow HH:MM - HH:MM 24-hour format (e.g., 09:30 - 11:00)"
        )
        String time,

        @NotBlank(message = "Room number is required")
        @Size(max = 40, message = "Room number must not exceed 40 characters")
        String room,

        @NotBlank(message = "Building name is required")
        @Size(max = 80, message = "Building name must not exceed 80 characters")
        String building
) {}
