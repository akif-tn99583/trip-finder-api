package com.technonext.tripfinder.service.trip.request;

import com.technonext.tripfinder.model.entity.DriverLocation;
import com.technonext.tripfinder.model.entity.TripRequest;

import java.util.List;

public interface DriverLocationService {
    /**
     * Insert or update driver locations for a trip
     * @param tripRequest TripRequest entity
     * @param locations List of driver location data
     */
    void upsertDriverLocations(TripRequest tripRequest, List<DriverLocation> locations);
}
