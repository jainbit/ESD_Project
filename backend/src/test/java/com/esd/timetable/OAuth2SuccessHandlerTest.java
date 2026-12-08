package com.esd.timetable;

import com.esd.timetable.entity.AppUser;
import com.esd.timetable.entity.Role;
import com.esd.timetable.repository.AppUserRepository;
import com.esd.timetable.security.JwtService;
import com.esd.timetable.security.OAuth2AuthenticationSuccessHandler;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OAuth2SuccessHandlerTest {

    private final JwtService jwtService = new JwtService(
            "esd-lab4-faculty-timetable-jwt-secret-key-2026-must-be-at-least-32-bytes",
            3600000L
    );

    @Test
    void unregisteredEmailRedirectsWithError() throws Exception {
        AppUserRepository repo = mock(AppUserRepository.class);
        when(repo.findByEmailIgnoreCaseWithEmployee("stranger@gmail.com")).thenReturn(Optional.empty());

        OAuth2AuthenticationSuccessHandler handler =
                new OAuth2AuthenticationSuccessHandler(repo, jwtService, "http://localhost:5173");

        MockHttpServletResponse response = new MockHttpServletResponse();
        handler.onAuthenticationSuccess(new MockHttpServletRequest(), response, mockAuth("stranger@gmail.com"));

        assertNotNull(response.getRedirectedUrl());
        assertTrue(response.getRedirectedUrl().contains("error=USER_NOT_REGISTERED"));
    }

    @Test
    void inactiveUserRedirectsWithError() throws Exception {
        AppUser inactive = new AppUser();
        inactive.setUserId(9L);
        inactive.setEmail("inactive@gmail.com");
        inactive.setFullName("Inactive User");
        inactive.setRole(Role.FACULTY);
        inactive.setIsActive(false);

        AppUserRepository repo = mock(AppUserRepository.class);
        when(repo.findByEmailIgnoreCaseWithEmployee("inactive@gmail.com")).thenReturn(Optional.of(inactive));

        OAuth2AuthenticationSuccessHandler handler =
                new OAuth2AuthenticationSuccessHandler(repo, jwtService, "http://localhost:5173");

        MockHttpServletResponse response = new MockHttpServletResponse();
        handler.onAuthenticationSuccess(new MockHttpServletRequest(), response, mockAuth("inactive@gmail.com"));

        assertNotNull(response.getRedirectedUrl());
        assertTrue(response.getRedirectedUrl().contains("error=USER_INACTIVE"));
    }

    @Test
    void registeredUserRedirectsWithValidJwt() throws Exception {
        AppUser admin = new AppUser();
        admin.setUserId(1L);
        admin.setEmail("admin.erp@example.com");
        admin.setFullName("Admin User");
        admin.setRole(Role.ADMIN);
        admin.setIsActive(true);

        AppUserRepository repo = mock(AppUserRepository.class);
        when(repo.findByEmailIgnoreCaseWithEmployee("admin.erp@example.com")).thenReturn(Optional.of(admin));

        OAuth2AuthenticationSuccessHandler handler =
                new OAuth2AuthenticationSuccessHandler(repo, jwtService, "http://localhost:5173");

        MockHttpServletResponse response = new MockHttpServletResponse();
        handler.onAuthenticationSuccess(new MockHttpServletRequest(), response, mockAuth("admin.erp@example.com"));

        String redirect = response.getRedirectedUrl();
        assertNotNull(redirect);
        assertTrue(redirect.startsWith("http://localhost:5173/oauth/callback#token="));
        String token = redirect.substring(redirect.indexOf("#token=") + 7);
        var parsed = jwtService.parseToken(token);
        assertEquals(Role.ADMIN, parsed.role());
        assertEquals("admin.erp@example.com", parsed.email());
    }

    private Authentication mockAuth(String email) {
        OAuth2User oAuth2User = new DefaultOAuth2User(
                List.of(),
                Map.of("email", email, "name", "Test User"),
                "email"
        );
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(oAuth2User);
        return auth;
    }
}
