package com.technonext.tripfinder.constants.status_dictionary;


import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AuthStatusDictionary {
    ACCESS_TOKEN_EXPIRED(         "401-001-4001-1", "Access token has expired"),
    MISSING_TOKEN(                "401-001-4002-1", "Access token is missing"),
    TOKEN_BLACKLISTED(            "401-001-4003-1", "Access Token has been revoked or blacklisted"),
    INVALID_TOKEN(                "401-001-4004-1", "Access Token is invalid or malformed"),
    REFRESH_TOKEN_EXPIRED(        "401-002-4001-1", "Refresh token has expired"),
    REFRESH_REUSED(               "401-002-4002-1", "Refresh token has been reused or compromised"),
    INVALID_TOKEN_TYPE(           "401-002-4003-1", "Token type is invalid"),
    SESSION_EXPIRED(              "401-003-4001-1", "Session has expired or does not exist. Please log in again"),
    SESSION_INVALID(              "401-003-4002-1", "Session is no longer valid or has been replaced"),
    SESSION_CONFLICT(             "401-003-4003-1", "This session has been terminated due to a login from another device"),
    SILENT_LOGIN_FAILED(          "401-003-4004-1", "Silent login failed");
    private final String statusCode;
    private final String message;
}
