package com.technonext.tripfinder.orchestration.identifier;

import com.technonext.tripfinder.enam.BookingType;
import com.technonext.tripfinder.enam.ScheduleType;
import com.technonext.tripfinder.enam.TripType;

public record StrategyIdentifier(
        ScheduleType scheduleType,
        BookingType bookingType,
        TripType tripType
) {}
