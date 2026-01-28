package com.technonext.tripfinder.orchestration.strategy.eta;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.util.Pair;
import com.technonext.tripfinder.enam.EventType;
import com.technonext.tripfinder.enam.LocationType;
import com.technonext.tripfinder.enam.TripStatus;
import com.technonext.tripfinder.model.dto.request.EtaRequestDTO;
import com.technonext.tripfinder.model.dto.request.EtaWithPolylineRequestDTO;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.EtaResponseDTO;
import com.technonext.tripfinder.model.dto.response.EtaWithPolylineResponseDTO;
import com.technonext.tripfinder.model.dto.response.ParticipantResponseDTO;
import com.technonext.tripfinder.model.entity.TripTracker;
import com.technonext.tripfinder.model.entity.TripTrackerLocation;
import com.technonext.tripfinder.repository.TripTrackerLocationRepository;
import com.technonext.tripfinder.repository.TripTrackerRepository;
import com.technonext.tripfinder.service.integration.EtaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Primary
@Component
@RequiredArgsConstructor
public class DefaultEtaStrategy implements EtaStrategy {

    private final EtaService etaService;
    private final TripTrackerRepository tripTrackerRepository;
    private final TripTrackerLocationRepository tripTrackerLocationRepository;
    private final ObjectMapper objectMapper;

    @Override
    public Pair<EtaResponseDTO, EtaResponseDTO> fetchEtaPair(TripRequestDTO tripRequest, List<ParticipantResponseDTO> drivers) {
        if (drivers == null || drivers.isEmpty()) {
            return Pair.of(null, null);
        }

        EtaResponseDTO pickUpEta = calculatePickupEta(tripRequest, drivers);
        EtaResponseDTO dropOffEta = calculateDropoffEta(tripRequest, drivers);
        try {
            log.info("Pick up eta for trip {}", objectMapper.writeValueAsString(pickUpEta));
            log.info("Drop off eta for trip {}", objectMapper.writeValueAsString(dropOffEta));
        } catch (JsonProcessingException e) {
            log.warn(e.getMessage());
        }
        return Pair.of(pickUpEta, dropOffEta);
    }

/*    public EtaResponseDTO calculatePickupEta(TripRequestDTO tripRequest , List<ParticipantResponseDTO>  currentBatch){
        List<EtaRequestDTO.Location> source = currentBatch.stream().map(p -> EtaRequestDTO.Location.builder()
                .participantId(p.getParticipantId())
                .latitude(p.getLocation().getLatitude())
                .longitude(p.getLocation().getLongitude())
                .build()).toList();
        EtaRequestDTO etaRequestDTO = EtaRequestDTO.builder()
                .service(tripRequest.getTripDetails().getService())
                .destination(EtaRequestDTO.Location.builder()
                        .participantId(tripRequest.getUserId())
                        .latitude(tripRequest.getPickup().getLatitude())
                        .longitude(tripRequest.getPickup().getLongitude())
                        .build())
                .sources(source)
                .build();
        //EtaResponseDTO eta = etaService.getDummyEtaResponse(etaRequestDTO);
        return etaService.calculateRequestEta(etaRequestDTO);
    }*/

    /*private EtaResponseDTO calculatePickupEta(TripRequestDTO tripRequest, List<ParticipantResponseDTO> drivers) {


        //TODO: use stream to separate drivers by event type
        Map<EventType, List<ParticipantResponseDTO>> driversByEventType = drivers.stream()
                .collect(Collectors.groupingBy(ParticipantResponseDTO::getEventType));

        List<ParticipantResponseDTO> tripDrivers = driversByEventType.getOrDefault(EventType.TRIP, new ArrayList<>());
        List<ParticipantResponseDTO> onlineDrivers = driversByEventType.getOrDefault(EventType.ONLINE, new ArrayList<>());

        List<EtaResponseDTO.PickUpEta> allPickupEtas = new ArrayList<>();

        //Processing ONLINE drivers in batch
        if (!onlineDrivers.isEmpty()) {
            List<EtaRequestDTO.Location> source = onlineDrivers.stream()
                    .map(p -> EtaRequestDTO.Location.builder()
                            .participantId(p.getParticipantId())
                            .latitude(p.getLocation().getLatitude())
                            .longitude(p.getLocation().getLongitude())
                            .build())
                    .toList();

            EtaRequestDTO request = EtaRequestDTO.builder()
                    .service(tripRequest.getTripDetails().getService())
                    .destination(EtaRequestDTO.Location.builder()
                            .participantId(tripRequest.getUserId())
                            .latitude(tripRequest.getPickup().getLatitude())
                            .longitude(tripRequest.getPickup().getLongitude())
                            .build())
                    .sources(source)
                    .build();

            EtaResponseDTO onlineEta = etaService.calculateRequestEta(request);
            if (onlineEta != null && onlineEta.getPickUpEtas() != null) {
                allPickupEtas.addAll(onlineEta.getPickUpEtas());
            }
        }

        //Processing TRIP drivers individually
        for (ParticipantResponseDTO tripDriver : tripDrivers) {
            try {
                String driverId = tripDriver.getParticipantId();

                // Get active trip
                TripTracker activeTrip = tripTrackerRepository.findRunningTripByDriver(driverId);
                if (activeTrip == null) {
                    log.warn("Driver {} is in TRIP state but no active trip found", driverId);
                    continue;
                }

                // Get DROP location
                TripTrackerLocation dropLocation = tripTrackerLocationRepository
                        .findByTripTrackerIdAndLocationTypeAndActiveTrue(activeTrip.getId(), LocationType.DROP);

                if (dropLocation == null) {
                    log.warn("Driver {} trip {} has no active DROP location", driverId, activeTrip.getTripId());
                    continue;
                }

                double dropLat = dropLocation.getLatitude();
                double dropLon = dropLocation.getLongitude();

                // Calculate ETA1: Current → Dropoff
                EtaResponseDTO eta1Response = calculateEtaBetweenTwoPoints(
                        tripRequest,
                        tripDriver.getLocation().getLatitude(),
                        tripDriver.getLocation().getLongitude(),
                        dropLat,
                        dropLon,
                        driverId
                );

                // Calculate ETA2: Dropoff → New Pickup
                EtaResponseDTO eta2Response = calculateEtaBetweenTwoPoints(
                        tripRequest,
                        dropLat,
                        dropLon,
                        tripRequest.getPickup().getLatitude(),
                        tripRequest.getPickup().getLongitude(),
                        driverId
                );

                // Combine ETA1 + ETA2
                if (eta1Response != null && eta1Response.getPickUpEtas() != null && !eta1Response.getPickUpEtas().isEmpty() &&
                        eta2Response != null && eta2Response.getPickUpEtas() != null && !eta2Response.getPickUpEtas().isEmpty()) {

                    EtaResponseDTO.PickUpEta eta1 = eta1Response.getPickUpEtas().getFirst();
                    EtaResponseDTO.PickUpEta eta2 = eta2Response.getPickUpEtas().getFirst();

                    EtaResponseDTO.PickUpEta combinedEta = EtaResponseDTO.PickUpEta.builder()
                            .participantId(driverId)
                            .driverDistanceToPickUp(eta1.getDriverDistanceToPickUp() + eta2.getDriverDistanceToPickUp())
                            .driverTimeToPickUp(eta1.getDriverTimeToPickUp() + eta2.getDriverTimeToPickUp())
                            .build();

                    log.info("Forward Dispatch ETA for driver {}: ETA1={}s + ETA2={}s = Total={}s",
                            driverId,
                            eta1.getDriverTimeToPickUp(),
                            eta2.getDriverTimeToPickUp(),
                            combinedEta.getDriverTimeToPickUp());

                    allPickupEtas.add(combinedEta);
                }

            } catch (Exception e) {
                log.error("Error calculating forward dispatch ETA for driver {}: {}",
                        tripDriver.getParticipantId(), e.getMessage(), e);
            }
        }

        // Return combined results
        return EtaResponseDTO.builder()
                .pickUpEtas(allPickupEtas)
                .build();
    }

    *//**
     * Helper method to calculate ETA between two points
     *//*
    private EtaResponseDTO calculateEtaBetweenTwoPoints(
            TripRequestDTO tripRequest,
            double fromLat, double fromLon,
            double toLat, double toLon,
            String participantId) {

        List<EtaRequestDTO.Location> source = List.of(
                EtaRequestDTO.Location.builder()
                        .participantId(participantId)
                        .latitude(fromLat)
                        .longitude(fromLon)
                        .build()
        );

        EtaRequestDTO request = EtaRequestDTO.builder()
                .service(tripRequest.getTripDetails().getService())
                .destination(EtaRequestDTO.Location.builder()
                        .participantId(participantId)
                        .latitude(toLat)
                        .longitude(toLon)
                        .build())
                .sources(source)
                .build();

        return etaService.calculateRequestEta(request);
    }*/


    private EtaResponseDTO calculatePickupEta(TripRequestDTO tripRequest, List<ParticipantResponseDTO> drivers) {
        //Separating drivers by event type
        Map<EventType, List<ParticipantResponseDTO>> driversByEventType = drivers.stream()
                .collect(Collectors.groupingBy(ParticipantResponseDTO::getEventType));

        List<ParticipantResponseDTO> tripDrivers = driversByEventType.getOrDefault(EventType.TRIP, new ArrayList<>());
        List<ParticipantResponseDTO> onlineDrivers = driversByEventType.getOrDefault(EventType.ONLINE, new ArrayList<>());

        List<EtaResponseDTO.PickUpEta> allPickupEtas = new ArrayList<>();

        //Processing ONLINE drivers in batch
        if (!onlineDrivers.isEmpty()) {
            List<EtaRequestDTO.Location> source = onlineDrivers.stream()
                    .map(p -> EtaRequestDTO.Location.builder()
                            .participantId(p.getParticipantId())
                            .latitude(p.getLocation().getLatitude())
                            .longitude(p.getLocation().getLongitude())
                            .build())
                    .toList();

            EtaRequestDTO request = EtaRequestDTO.builder()
                    .service(tripRequest.getTripDetails().getService())
                    .destination(EtaRequestDTO.Location.builder()
                            .participantId(tripRequest.getUserId())
                            .latitude(tripRequest.getPickup().getLatitude())
                            .longitude(tripRequest.getPickup().getLongitude())
                            .build())
                    .sources(source)
                    .build();

            EtaResponseDTO onlineEta = etaService.calculateRequestEta(request);
            if (onlineEta != null && onlineEta.getPickUpEtas() != null) {
                allPickupEtas.addAll(onlineEta.getPickUpEtas());
                log.info("Calculated ETA for {} ONLINE drivers", onlineEta.getPickUpEtas().size());
            }
        }

        //Processing TRIP drivers individually using polyline API
        if (!tripDrivers.isEmpty()) {
            for (ParticipantResponseDTO tripDriver : tripDrivers) {
                try {
                    String driverId = tripDriver.getParticipantId();

                    // Get active trip from database
                    TripTracker activeTrip = tripTrackerRepository.findRunningTripByDriver(driverId);
                    if (activeTrip == null) {

                        //TODO: Investigate why driver is in TRIP state but no active trip found

                        // Calculate ETA for this single driver as if they were ONLINE
                        List<EtaRequestDTO.Location> source = List.of(
                                EtaRequestDTO.Location.builder()
                                        .participantId(tripDriver.getParticipantId())
                                        .latitude(tripDriver.getLocation().getLatitude())
                                        .longitude(tripDriver.getLocation().getLongitude())
                                        .build()
                        );

                        EtaRequestDTO request = EtaRequestDTO.builder()
                                .service(tripRequest.getTripDetails().getService())
                                .destination(EtaRequestDTO.Location.builder()
                                        .participantId(tripRequest.getUserId())
                                        .latitude(tripRequest.getPickup().getLatitude())
                                        .longitude(tripRequest.getPickup().getLongitude())
                                        .build())
                                .sources(source)
                                .build();
                        EtaResponseDTO onlineEta = etaService.calculateRequestEta(request);
                        if (onlineEta != null && onlineEta.getPickUpEtas() != null) {
                            allPickupEtas.addAll(onlineEta.getPickUpEtas());
                            log.info("Calculated ETA for driver {} as ONLINE (fallback from TRIP)", driverId);
                        }

                        log.warn("Driver {} is in TRIP state but no active trip found", driverId);
                        continue;
                    }

                    // Get DROP location from database
                    TripTrackerLocation dropLocation = tripTrackerLocationRepository
                            .findByTripTrackerIdAndLocationTypeAndActiveTrue(activeTrip.getId(), LocationType.DROP);

                    if (dropLocation == null) {
                        log.warn("Driver {} trip {} has no active DROP location", driverId, activeTrip.getTripId());
                        continue;
                    }

                    double dropLat = dropLocation.getLatitude();
                    double dropLon = dropLocation.getLongitude();

                    log.info("Driver {}: current trip={}, dropoff=({}, {})",
                            driverId, activeTrip.getTripId(), dropLat, dropLon);

                    // Calculate forward dispatch ETA using polyline API
                    EtaResponseDTO.PickUpEta forwardDispatchEta = calculateForwardDispatchEtaWithPolyline(
                            tripRequest,
                            tripDriver,
                            dropLat,
                            dropLon
                    );

                    if (forwardDispatchEta != null) {
                        allPickupEtas.add(forwardDispatchEta);
                        log.info("Forward Dispatch ETA for driver {}: Total={}min, Distance={}km",
                                driverId,
                                forwardDispatchEta.getDriverTimeToPickUp(),
                                forwardDispatchEta.getDriverDistanceToPickUp());
                    }

                } catch (Exception e) {
                    log.error("Error calculating forward dispatch ETA for driver {}: {}",
                            tripDriver.getParticipantId(), e.getMessage(), e);
                }
            }
        }

        log.info("Total ETAs calculated: {}", allPickupEtas.size());

        // Return combined results
        return EtaResponseDTO.builder()
                .pickUpEtas(allPickupEtas)
                .build();
    }

    /**
     * Calculating forward dispatch ETA using polyline API with waypoint
     * Route: Driver current location → Current passenger drop off → New pickup
     */
    private EtaResponseDTO.PickUpEta calculateForwardDispatchEtaWithPolyline(
            TripRequestDTO tripRequest,
            ParticipantResponseDTO tripDriver,
            double dropoffLat,
            double dropoffLon) {

        String driverId = tripDriver.getParticipantId();

        try {
            // Build request: Origin (driver) → Waypoint (dropoff) → Destination (new pickup)
            EtaWithPolylineRequestDTO polylineRequest = EtaWithPolylineRequestDTO.builder()
                    .service(tripRequest.getTripDetails().getService())
                    .origin(EtaWithPolylineRequestDTO.Location.builder()
                            .latitude(tripDriver.getLocation().getLatitude())
                            .longitude(tripDriver.getLocation().getLongitude())
                            .build())
                    .destination(EtaWithPolylineRequestDTO.Location.builder()
                            .latitude(tripRequest.getPickup().getLatitude())
                            .longitude(tripRequest.getPickup().getLongitude())
                            .build())
                    .waypoints(List.of(
                            EtaWithPolylineRequestDTO.Waypoint.builder()
                                    .stoppage(EtaWithPolylineRequestDTO.Location.builder()
                                            .latitude(dropoffLat)
                                            .longitude(dropoffLon)
                                            .build())
                                    .waypointOrder(1)
                                    .build()
                    ))
                    .build();

            log.debug("Polyline request for driver {}: origin=({}, {}), waypoint=({}, {}), destination=({}, {})",
                    driverId,
                    tripDriver.getLocation().getLatitude(), tripDriver.getLocation().getLongitude(),
                    dropoffLat, dropoffLon,
                    tripRequest.getPickup().getLatitude(), tripRequest.getPickup().getLongitude());

            // Call polyline API
            EtaWithPolylineResponseDTO polylineResponse = etaService.calculateEtaWithPolyline(polylineRequest);

            if (polylineResponse == null) {
                log.warn("Polyline API returned null for driver {}", driverId);
                return null;
            }

            Integer durationMinutes = polylineResponse.getDuration() != null
                    ? polylineResponse.getDuration().intValue()
                    : null;

            Double distanceKm = polylineResponse.getDistance();

            if (durationMinutes == null || distanceKm == null) {
                log.warn("Invalid polyline response for driver {}: duration={}m, distance={}km",
                        driverId, durationMinutes, distanceKm);
                return null;
            }

            log.info("Polyline API response for driver {}: duration={}min, distance={}km",
                    driverId,
                    durationMinutes,
                    distanceKm);

            return EtaResponseDTO.PickUpEta.builder()
                    .participantId(driverId)
                    .driverTimeToPickUp(durationMinutes)
                    .driverDistanceToPickUp(distanceKm)
                    .build();

        } catch (Exception e) {
            log.error("Error calling polyline API for driver {}: {}", driverId, e.getMessage(), e);
            return null;
        }
    }

    private EtaResponseDTO calculateDropoffEta(TripRequestDTO tripRequest, List<ParticipantResponseDTO> drivers) {
        List<EtaRequestDTO.Location> source = drivers.stream().map(p -> EtaRequestDTO.Location.builder()
                .participantId(p.getParticipantId())
                .latitude(tripRequest.getPickup().getLatitude())
                .longitude(tripRequest.getPickup().getLongitude())
                .build()).toList();
        EtaRequestDTO request = EtaRequestDTO.builder()
                .service(tripRequest.getTripDetails().getService())
                .destination(EtaRequestDTO.Location.builder()
                        .participantId(tripRequest.getUserId())
                        .latitude(tripRequest.getDrop().getLatitude())
                        .longitude(tripRequest.getDrop().getLongitude())
                        .build())
                .sources(source)
                .build();
        //EtaResponseDTO eta = etaService.getDummyEtaResponse(etaRequestDTO);
        return etaService.calculateRequestEta(request);
    }
}