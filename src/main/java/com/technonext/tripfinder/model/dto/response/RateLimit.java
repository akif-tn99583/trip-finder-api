package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RateLimit {

    private int limit;
    private int remaining;
    private Instant reset;
    @JsonProperty("retry_after")
    private String retryAfter;

    public static RateLimit create(int limit, int remaining, Instant reset) {
        return RateLimit.builder()
                .limit(limit)
                .remaining(remaining)
                .reset(reset)
                .build();
    }

    public static RateLimit exceeded(int limit, Instant reset, String retryAfter) {
        return RateLimit.builder()
                .limit(limit)
                .remaining(0)
                .reset(reset)
                .retryAfter(retryAfter)
                .build();
    }
}
