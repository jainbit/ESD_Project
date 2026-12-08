package com.esd.timetable.repository;

import com.esd.timetable.entity.StudentCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface StudentCourseRepository extends JpaRepository<StudentCourse, Long> {

    @Query("SELECT sc FROM StudentCourse sc " +
           "JOIN FETCH sc.student s " +
           "JOIN FETCH s.domain " +
           "LEFT JOIN FETCH s.specialisation " +
           "WHERE sc.course.courseId = :courseId " +
           "ORDER BY s.rollNumber ASC")
    List<StudentCourse> findEnrolledStudentsByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT sc.course.courseId, COUNT(sc.id) FROM StudentCourse sc WHERE sc.course.courseId IN :courseIds GROUP BY sc.course.courseId")
    List<Object[]> countEnrollmentsByCourseIds(@Param("courseIds") Collection<Long> courseIds);

    long countByCourseCourseId(Long courseId);

    boolean existsByStudentStudentIdAndCourseCourseId(Long studentId, Long courseId);

    Optional<StudentCourse> findByStudentStudentIdAndCourseCourseId(Long studentId, Long courseId);
}
