package com.esd.timetable.security;

import com.esd.timetable.entity.AppUser;
import com.esd.timetable.repository.AppUserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final AppUserRepository appUserRepository;
    private final JwtService jwtService;
    private final String frontendUrl;

    public OAuth2AuthenticationSuccessHandler(
            AppUserRepository appUserRepository,
            JwtService jwtService,
            @Value("${app.frontend-url}") String frontendUrl) {
        this.appUserRepository = appUserRepository;
        this.jwtService = jwtService;
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");

        if (email == null || email.isBlank()) {
            redirectWithError(response, "EMAIL_MISSING",
                    "Google did not return an email address for this account.");
            return;
        }

        AppUser appUser = appUserRepository.findByEmailIgnoreCaseWithEmployee(email).orElse(null);
        if (appUser == null) {
            redirectWithError(response, "USER_NOT_REGISTERED",
                    "The Google account (" + email + ") is not registered in Academic ERP.");
            return;
        }

        if (!Boolean.TRUE.equals(appUser.getIsActive())) {
            redirectWithError(response, "USER_INACTIVE",
                    "Your Academic ERP account (" + email + ") is currently deactivated.");
            return;
        }

        String token = jwtService.generateToken(appUser);
        String redirectUrl = frontendUrl + "/oauth/callback#token=" + URLEncoder.encode(token, StandardCharsets.UTF_8);
        response.sendRedirect(redirectUrl);
    }

    private void redirectWithError(HttpServletResponse response, String code, String message) throws IOException {
        String url = UriComponentsBuilder.fromUriString(frontendUrl + "/oauth/callback")
                .queryParam("error", code)
                .queryParam("message", message)
                .build()
                .encode()
                .toUriString();
        response.sendRedirect(url);
    }
}
