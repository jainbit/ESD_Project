package com.esd.timetable.repository;

import com.esd.timetable.entity.SpecialisationCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface SpecialisationCourseRepository extends JpaRepository<SpecialisationCourse, Long> {

    @Query("SELECT sc FROM SpecialisationCourse sc JOIN FETCH sc.specialisation JOIN FETCH sc.course WHERE sc.course.courseId IN :courseIds")
    List<SpecialisationCourse> findByCourseIdIn(@Param("courseIds") Collection<Long> courseIds);
}
