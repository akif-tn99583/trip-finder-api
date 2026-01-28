package com.technonext.tripfinder.model.dto;

import com.technonext.tripfinder.enam.ServiceType;
import com.technonext.tripfinder.enam.TripType;

public record ServiceTripKey(
        ServiceType serviceType,
        TripType tripType) {}
