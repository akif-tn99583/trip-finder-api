package com.technonext.tripfinder.utils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class DateTimeUtils {

    private DateTimeUtils() {}

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_INSTANT;

    // Returns the current timestamp in ISO 8601 format (UTC)
    public static String getIsoTimestamp() {
        return  DateTimeUtils.createInstantNow()
                .truncatedTo(ChronoUnit.MILLIS)
                .atOffset(ZoneOffset.UTC)
                .format(ISO_FORMATTER);
    }

    /**
     * to create LocalDateTime now and Convert LocalDateTime to Instant using UTC
     */
    public static Instant createInstantNow() {
        LocalDateTime localDateTime = LocalDateTime.now();
        return localDateTime.atZone(ZoneOffset.UTC).toInstant();
    }

    /**
     * Convert LocalDateTime to Instant using UTC
     */
    public static Instant toInstantUtc(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return localDateTime.atZone(ZoneOffset.UTC).toInstant();
    }

}
