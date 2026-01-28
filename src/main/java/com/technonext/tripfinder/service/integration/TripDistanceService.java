package com.technonext.tripfinder.service.integration;

import com.technonext.tripfinder.model.dto.LatLng;
import com.technonext.tripfinder.model.dto.response.ServiceStatus;
import com.technonext.tripfinder.model.dto.response.TripDetails;
import com.technonext.tripfinder.utils.CsvRoadNetworkLoader;
import lombok.Data;

import java.time.Instant;
import java.util.List;


public interface TripDistanceService {

    ServiceStatus getStatus();

    double calculateTripDistanceWithMapMatching(
            String participantId,
            Instant from,
            Instant to,
            String tripId,
            CsvRoadNetworkLoader networkLoader, String token);

    double calculateTripDistanceWithMapMatching(
            String participantId,
            Instant from,
            Instant to,
            String tripId,
            CsvRoadNetworkLoader networkLoader,
            String token,
            Double startLatitude,
            Double startLongitude,
            Double endLatitude,
            Double endLongitude);

}
