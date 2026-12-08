package com.esd.timetable.service;

import com.esd.timetable.dto.AuthConfigResponse;
import com.esd.timetable.dto.UserProfileDto;
import com.esd.timetable.entity.AppUser;
import com.esd.timetable.entity.Employee;
import com.esd.timetable.exception.ResourceNotFoundException;
import com.esd.timetable.repository.AppUserRepository;
import com.esd.timetable.security.AuthenticatedUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final String googleClientId;

    public AuthService(
            AppUserRepository appUserRepository,
            @Value("${spring.security.oauth2.client.registration.google.client-id:}") String googleClientId) {
        this.appUserRepository = appUserRepository;
        this.googleClientId = googleClientId;
    }

    public AuthConfigResponse getAuthConfig() {
        boolean configured = googleClientId != null
                && !googleClientId.isBlank()
                && !"not-configured".equalsIgnoreCase(googleClientId.trim());
        return new AuthConfigResponse(configured, "/oauth2/authorization/google");
    }

    @Transactional(readOnly = true)
    public UserProfileDto getCurrentUserProfile(AuthenticatedUser principal) {
        AppUser user = appUserRepository.findByEmailIgnoreCaseWithEmployee(principal.email())
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND",
                        "Authenticated user account was not found."));
        return toUserProfileDto(user);
    }

    public UserProfileDto toUserProfileDto(AppUser user) {
        Employee emp = user.getEmployee();
        return new UserProfileDto(
                user.getUserId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().name(),
                Boolean.TRUE.equals(user.getIsActive()),
                emp != null ? emp.getEmployeeId() : null,
                emp != null ? emp.getTitle() : null,
                emp != null && emp.getDepartment() != null ? emp.getDepartment().getName() : null,
                emp != null ? emp.getPhotographPath() : null
        );
    }
}
