package com.technonext.tripfinder.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

@Data
@Validated
@Configuration
@ConfigurationProperties(prefix = "map.matching")
public class MapMatchingProperties {

    @Positive
    private double candidateRadiusMeters;

    @Min(1)
    private int maxCandidatesPerPoint;

    @Positive
    private double gpsStdDevMeters;

    @Positive
    private double transitionBetaMeters;
}