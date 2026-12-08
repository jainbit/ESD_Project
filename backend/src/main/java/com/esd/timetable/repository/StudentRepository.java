package com.esd.timetable.repository;

import com.esd.timetable.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @Query("SELECT s FROM Student s JOIN FETCH s.domain LEFT JOIN FETCH s.specialisation ORDER BY s.rollNumber")
    List<Student> findAllWithDomainAndSpecialisation();
}
