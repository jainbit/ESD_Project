package com.esd.timetable.repository;

import com.esd.timetable.entity.FacultyCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FacultyCourseRepository extends JpaRepository<FacultyCourse, Long> {

    @Query("SELECT fc FROM FacultyCourse fc JOIN FETCH fc.course WHERE fc.faculty.employeeId = :employeeId ORDER BY fc.course.courseCode")
    List<FacultyCourse> findByFacultyEmployeeIdWithCourse(@Param("employeeId") Long employeeId);

    boolean existsByFacultyEmployeeIdAndCourseCourseId(Long employeeId, Long courseId);

    Optional<FacultyCourse> findByFacultyEmployeeIdAndCourseCourseId(Long employeeId, Long courseId);

    @Query("SELECT fc FROM FacultyCourse fc JOIN FETCH fc.faculty WHERE fc.course.courseId = :courseId")
    List<FacultyCourse> findByCourseIdWithFaculty(@Param("courseId") Long courseId);
}
