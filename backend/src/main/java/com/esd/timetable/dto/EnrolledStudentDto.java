package com.esd.timetable.dto;

import java.math.BigDecimal;

public record EnrolledStudentDto(
        Long studentId,
        String rollNumber,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String photographPath,
        BigDecimal cgpa,
        Integer totalCredits,
        Integer graduationYear,
        String domainProgram,
        String domainBatch,
        String specialisationCode,
        String specialisationName,
        String comments
) {}
