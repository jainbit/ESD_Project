package com.esd.timetable.repository;

import com.esd.timetable.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    @Query("SELECT u FROM AppUser u LEFT JOIN FETCH u.employee e LEFT JOIN FETCH e.department WHERE LOWER(u.email) = LOWER(:email)")
    Optional<AppUser> findByEmailIgnoreCaseWithEmployee(@Param("email") String email);

    @Query("SELECT u FROM AppUser u LEFT JOIN FETCH u.employee e LEFT JOIN FETCH e.department ORDER BY u.userId")
    List<AppUser> findAllWithEmployee();
}
