package com.esd.timetable.dto;

public record AuthConfigResponse(
        boolean googleOAuthConfigured,
        String oauthLoginUrl
) {}
