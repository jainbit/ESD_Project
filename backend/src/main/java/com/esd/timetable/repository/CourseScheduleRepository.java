package com.esd.timetable.repository;

import com.esd.timetable.entity.CourseSchedule;
import com.esd.timetable.entity.DayOfWeekSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface CourseScheduleRepository extends JpaRepository<CourseSchedule, Long> {

    @Query("SELECT cs FROM CourseSchedule cs JOIN FETCH cs.course WHERE cs.course.courseId IN :courseIds")
    List<CourseSchedule> findByCourseIdIn(@Param("courseIds") Collection<Long> courseIds);

    List<CourseSchedule> findByCourseCourseId(Long courseId);

    List<CourseSchedule> findByDayAndRoomIgnoreCaseAndBuildingIgnoreCase(DayOfWeekSlot day, String room, String building);

    @Query("SELECT cs FROM CourseSchedule cs JOIN FETCH cs.course WHERE cs.course.courseId IN :courseIds AND cs.day = :day")
    List<CourseSchedule> findByCourseIdsAndDay(@Param("courseIds") Collection<Long> courseIds, @Param("day") DayOfWeekSlot day);

    @Query("SELECT cs FROM CourseSchedule cs JOIN FETCH cs.course ORDER BY cs.day, cs.time")
    List<CourseSchedule> findAllWithCourse();
}
