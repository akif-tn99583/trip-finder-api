package com.technonext.tripfinder.service.trip.track.impl;

import com.technonext.tripfinder.enam.LocationType;
import com.technonext.tripfinder.exception.BusinessValidationException;
import com.technonext.tripfinder.model.dto.request.DriverStatusRequest;
import com.technonext.tripfinder.model.entity.TripTracker;
import com.technonext.tripfinder.model.entity.TripTrackerLocation;
import com.technonext.tripfinder.repository.TripTrackerLocationRepository;
import com.technonext.tripfinder.repository.TripTrackerRepository;
import com.technonext.tripfinder.service.trip.track.TripTrackerLocationService;
import com.technonext.tripfinder.utils.DateTimeUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static com.technonext.tripfinder.constants.status_dictionary.TripTrackerStatusDictionary.FAILED_LOCATION_BELONGING_ERROR;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripTrackerLocationServiceImpl implements TripTrackerLocationService {

    private final TripTrackerRepository tripTrackerRepository;
    private final TripTrackerLocationRepository tripTrackerLocationRepository;

    @Override
    @Transactional
    public void completeLocation(DriverStatusRequest request, TripTrackerLocation location) {

        log.info("Completing location: locationId={}, tripId={}",
                location.getId(), request.getTripId());

        // Validate the location belongs to the trip (for safety)
        TripTracker tripTracker = location.getTripTracker();
        if (!tripTracker.getTripId().equals(request.getTripId())) {
            throw new BusinessValidationException(
                    FAILED_LOCATION_BELONGING_ERROR.getStatusCode(),
                    FAILED_LOCATION_BELONGING_ERROR.getMessage()
            );
        }

        // 1. Mark existing location completed
        location.setCompleted(true);
        location.setCompletedAt(DateTimeUtils.createInstantNow());
        location.setCompletedFromLatitude(request.getLatitude());
        location.setCompletedFromLongitude(request.getLongitude());

        tripTrackerLocationRepository.save(location);

        // 3. Update live driver position on trip
        tripTracker.setDriverCurrentLat(request.getLatitude());
        tripTracker.setDriverCurrentLng(request.getLongitude());
        tripTrackerRepository.save(tripTracker);

        log.info("Location {} marked completed for trip {}", location.getId(), request.getTripId());
    }

    @Override
    @Transactional
    public void replaceActiveLocations(TripTracker tracker, List<TripTrackerLocation> newLocations) {
        if(newLocations == null || newLocations.isEmpty()){
            log.info("No new locations provided for tripTrackerId={}. Skipping replaceActiveLocations.", tracker.getTripId());
            return;
        }

        long trackerId = tracker.getId();

        // 1️ Fetch all active + incomplete rows
        List<TripTrackerLocation> oldActive =
                tripTrackerLocationRepository.findByTripTrackerIdAndActiveTrueAndCompletedFalse(trackerId);

        // 2️ Deactivate them
        oldActive.forEach(loc -> loc.setActive(false));

        // 3️ Prepare new locations
        for (TripTrackerLocation loc : newLocations) {
            loc.setId(null);                 // ensure INSERT
            loc.setTripTracker(tracker);
            loc.setActive(true);
            loc.setCompleted(false);
            loc.setCompletedFromLatitude(null);
            loc.setCompletedFromLongitude(null);
            if(loc.getLocationType() == LocationType.NEW_CURRENT_LOCATION){
                loc.setCompleted(true);
            }
        }

        // 4️ Combine both lists into ONE saveAll()
        List<TripTrackerLocation> combined = new ArrayList<>();
        combined.addAll(oldActive);
        combined.addAll(newLocations);

        tripTrackerLocationRepository.saveAll(combined);
    }
}
