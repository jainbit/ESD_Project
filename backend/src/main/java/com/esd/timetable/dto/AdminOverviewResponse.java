package com.esd.timetable.dto;

import java.util.List;

public record AdminOverviewResponse(
        int totalFaculties,
        int totalCourses,
        int totalScheduleSlots,
        int totalStudents,
        List<FacultySummaryDto> faculties,
        List<CourseOptionDto> courses,
        List<EnrolledStudentDto> students,
        List<UserProfileDto> users
) {}
