package com.esd.timetable.dto;

import java.util.List;

public record CourseStudentsResponse(
        TimetableCourseDto course,
        int enrolledCount,
        List<EnrolledStudentDto> students
) {}
