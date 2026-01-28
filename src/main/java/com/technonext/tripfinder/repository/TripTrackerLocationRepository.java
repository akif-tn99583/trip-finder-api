package com.technonext.tripfinder.repository;

import com.technonext.tripfinder.enam.LocationType;
import com.technonext.tripfinder.model.entity.TripTrackerLocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TripTrackerLocationRepository extends JpaRepository<TripTrackerLocation, Long> {

    TripTrackerLocation findByTripTrackerIdAndStoppageOrderAndActiveTrue(
            Long tripTrackerId,
            Integer stoppageOrder
    );

    TripTrackerLocation findByTripTrackerIdAndLocationTypeAndActiveTrue(
            Long tripTrackerId,
            LocationType type
    );

    List<TripTrackerLocation> findByTripTrackerIdAndActiveTrueAndCompletedFalse(Long tripTrackerId);

}
