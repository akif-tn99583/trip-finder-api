package com.technonext.tripfinder.enam;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum DriverAccountStatus {
    ACTIVE,
    REGISTRATION_IN_PROGRESS,
    REGISTRATION_PENDING,
    REGISTRATION_COMPLETED,
    REGISTRATION_FAILED,
    REGISTRATION_PENDING_REVIEW,
    REGISTRATION_RESUBMIT_REQUIRED,
    VERIFICATION_IN_PROGRESS,
    SUSPENDED,
    BANNED
}
