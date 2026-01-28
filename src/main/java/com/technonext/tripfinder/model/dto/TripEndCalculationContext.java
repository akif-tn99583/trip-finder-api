package com.technonext.tripfinder.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@AllArgsConstructor
@Getter
public class TripEndCalculationContext {
    private Instant endedAt;
    private int finalDropOffEta;
    private double finalDropOffDistance;
}
