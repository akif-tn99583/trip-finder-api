package com.technonext.tripfinder.enam;

public enum RatingStatus {
    PENDING,   // Trip finished, waiting for user/driver to give rating
    RATED,      // Rating successfully submitted
    SKIPPED,
    NO_RATING
}
