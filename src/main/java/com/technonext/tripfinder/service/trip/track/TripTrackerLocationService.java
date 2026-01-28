package com.technonext.tripfinder.service.trip.track;

import com.technonext.tripfinder.model.dto.request.DriverStatusRequest;
import com.technonext.tripfinder.model.entity.TripTracker;
import com.technonext.tripfinder.model.entity.TripTrackerLocation;

import java.util.List;

public interface TripTrackerLocationService {
    void completeLocation(DriverStatusRequest request, TripTrackerLocation location);
    void replaceActiveLocations(TripTracker tripTracker, List<TripTrackerLocation> newLocations);
}