package com.technonext.tripfinder.service.internal.impl;

import com.technonext.tripfinder.model.dto.RatingSubmittedEvent;
import com.technonext.tripfinder.model.entity.TripTracker;
import com.technonext.tripfinder.repository.TripTrackerRepository;
import com.technonext.tripfinder.service.internal.RatingEventService;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class RatingEventServiceImpl implements RatingEventService {

    private final TripTrackerRepository tripTrackerRepository;
    @Override
    @Transactional
    public void userRatingEvent(RatingSubmittedEvent ratingSubmittedEvent) {
        // Implementation for handling user rating event

        log.info("Processing user rating event for trip: {}", ratingSubmittedEvent.getTripId());

        TripTracker tripTracker = tripTrackerRepository.findByTripId(ratingSubmittedEvent.getTripId());

        if (tripTracker == null) {
            log.error("Trip not found with ID: {}", ratingSubmittedEvent.getTripId());
            throw new IllegalArgumentException("Trip not found: " + ratingSubmittedEvent.getTripId());
        }

        tripTracker.setRatingValueByUser(ratingSubmittedEvent.getRatingValue());
        tripTracker.setRatingByUserToDriver(ratingSubmittedEvent.getStatus());
        tripTracker.setRatingId(ratingSubmittedEvent.getRatingId());

        // Save the updated trip
        tripTrackerRepository.save(tripTracker);
        log.info("User rating saved successfully for trip: {}", ratingSubmittedEvent.getTripId());

    }

    @Override
    @Transactional
    public void driverRatingEvent(RatingSubmittedEvent ratingSubmittedEvent) {
        // Implementation for handling driver rating event
        log.info("Processing driver rating event for trip: {}", ratingSubmittedEvent.getTripId());

        TripTracker tripTracker = tripTrackerRepository.findByTripId(ratingSubmittedEvent.getTripId());

        if (tripTracker == null) {
            log.error("Trip not found with ID: {}", ratingSubmittedEvent.getTripId());
            throw new IllegalArgumentException("Trip not found: " + ratingSubmittedEvent.getTripId());
        }

        tripTracker.setRatingValueByDriver(ratingSubmittedEvent.getRatingValue());
        tripTracker.setRatingByDriverToUser(ratingSubmittedEvent.getStatus());
        tripTracker.setRatingId(ratingSubmittedEvent.getRatingId());

        // Save the updated trip
        tripTrackerRepository.save(tripTracker);
        log.info("Driver rating saved successfully for trip: {}", ratingSubmittedEvent.getTripId());


    }
}
