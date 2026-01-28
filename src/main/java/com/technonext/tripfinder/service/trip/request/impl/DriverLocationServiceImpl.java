package com.technonext.tripfinder.service.trip.request.impl;


import com.technonext.tripfinder.model.entity.DriverLocation;
import com.technonext.tripfinder.model.entity.TripRequest;
import com.technonext.tripfinder.service.trip.request.DriverLocationService;
import com.technonext.tripfinder.repository.TripRequestRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@Primary
@RequiredArgsConstructor
public class DriverLocationServiceImpl implements DriverLocationService {

    private final TripRequestRepository tripRequestRepository;
    private final String CLASS_NAME = this.getClass().getSimpleName();

    @Override
    @Transactional
    public void upsertDriverLocations(TripRequest tripRequest, List<DriverLocation> newLocations) {
        final String method = "upsertDriverLocations";
        String tripRequestId = tripRequest.getClientTripRequestId();
        log.info("{}::{} - Start. TripRequestId={}, newLocationsCount={}",
                CLASS_NAME, method, tripRequestId, newLocations.size());

        List<DriverLocation> existingLocations = tripRequest.getDriversLocation();

        for (DriverLocation newLocation : newLocations) {
            Optional<DriverLocation> existing = existingLocations.stream()
                    .filter(d -> d.getDriverId().equals(newLocation.getDriverId()))
                    .findFirst();

            if (existing.isPresent()) {
                DriverLocation current = existing.get();
                log.info("{}::{} - Updating location for DriverId={}. Old(lat={}, lng={}), New(lat={}, lng={})",
                        CLASS_NAME, method, current.getDriverId(),
                        current.getLatitude(), current.getLongitude(),
                        newLocation.getLatitude(), newLocation.getLongitude());

                current.setLatitude(newLocation.getLatitude());
                current.setLongitude(newLocation.getLongitude());
            } else {
                newLocation.setTripRequest(tripRequest);
                existingLocations.add(newLocation);
                log.info("{}::{} - Adding new driver location. DriverId={}, lat={}, lng={}",
                        CLASS_NAME, method,
                        newLocation.getDriverId(),
                        newLocation.getLatitude(), newLocation.getLongitude());
            }
        }

        tripRequestRepository.save(tripRequest); // Cascade saves DriverLocation
        log.info("{}::{} - Completed upsert for TripRequestId={}. TotalLocations={}",
                CLASS_NAME, method, tripRequestId, existingLocations.size());
    }

}
