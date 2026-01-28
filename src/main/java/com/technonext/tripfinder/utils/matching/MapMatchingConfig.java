package com.technonext.tripfinder.utils.matching;

import lombok.Getter;

/**
 * Configuration parameters for HMM-based map matching algorithm.
 *
 * These parameters control the behavior and accuracy of the map matching:
 * - GPS standard deviation: accounts for GPS measurement error
 * - Transition beta: controls how much we penalize route deviations
 * - Candidate radius: how far from GPS point to search for road nodes
 * - Max candidates: limits computational complexity
 */
@Getter
public class MapMatchingConfig {

    private final double gpsStdDevMeters;
    private final double transitionBetaMeters;
    private final double candidateRadiusMeters;
    private final int maxCandidatesPerPoint;

    private MapMatchingConfig(Builder builder) {
        this.gpsStdDevMeters = builder.gpsStdDevMeters;
        this.transitionBetaMeters = builder.transitionBetaMeters;
        this.candidateRadiusMeters = builder.candidateRadiusMeters;
        this.maxCandidatesPerPoint = builder.maxCandidatesPerPoint;
    }

    public static MapMatchingConfig createDefault() {
        return new Builder().build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private double gpsStdDevMeters = 10.0;          // GPS error standard deviation
        private double transitionBetaMeters = 20.0;      // Transition smoothness parameter
        private double candidateRadiusMeters = 50.0;     // Search radius for road nodes
        private int maxCandidatesPerPoint = 10;           // Max candidates per GPS point


        public Builder gpsStdDevMeters(double gpsStdDevMeters) {
            this.gpsStdDevMeters = Math.max(1.0, gpsStdDevMeters);
            return this;
        }

        public Builder transitionBetaMeters(double transitionBetaMeters) {
            this.transitionBetaMeters = Math.max(1.0, transitionBetaMeters);
            return this;
        }

        public Builder candidateRadiusMeters(double candidateRadiusMeters) {
            this.candidateRadiusMeters = Math.max(10.0, candidateRadiusMeters);
            return this;
        }

        public Builder maxCandidatesPerPoint(int maxCandidatesPerPoint) {
            this.maxCandidatesPerPoint = Math.max(1, maxCandidatesPerPoint);
            return this;
        }

        public MapMatchingConfig build() {
            return new MapMatchingConfig(this);
        }
    }
}