package com.esd.timetable.repository;

import com.esd.timetable.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Query("SELECT e FROM Employee e JOIN FETCH e.department WHERE e.employeeId = :id")
    Optional<Employee> findByIdWithDepartment(@Param("id") Long id);

    @Query("SELECT e FROM Employee e JOIN FETCH e.department d WHERE LOWER(d.name) <> 'administration' ORDER BY e.employeeId")
    List<Employee> findAllTeachingFaculty();

    @Query("SELECT e FROM Employee e JOIN FETCH e.department ORDER BY e.employeeId")
    List<Employee> findAllWithDepartment();
}
