// Package: com.technonext.tripfinder.service.impl

package com.technonext.tripfinder.service.internal.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.tripfinder.cache.service.TripParticipantStatusCache;
import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.exception.NotFoundException;
import com.technonext.tripfinder.model.dto.CancellationContext;
import com.technonext.tripfinder.model.dto.LatLng;
import com.technonext.tripfinder.model.dto.ValidationResult;
import com.technonext.tripfinder.model.dto.request.*;
import com.technonext.tripfinder.model.dto.response.CancellationAmountResponseDTO;
import com.technonext.tripfinder.model.dto.response.CityCountryInfo;
import com.technonext.tripfinder.model.dto.response.TripTrackerCancelResponseDTO;
import com.technonext.tripfinder.model.dto.response.TripTrackerRadiusResponseDTO;
import com.technonext.tripfinder.model.entity.TripCancellationFee;
import com.technonext.tripfinder.model.entity.TripTracker;
import com.technonext.tripfinder.model.entity.TripTrackerLocation;
import com.technonext.tripfinder.repository.TripCancellationFeeRepository;
import com.technonext.tripfinder.repository.TripTrackerRepository;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.integration.FareService;
import com.technonext.tripfinder.service.integration.NotificationService;
import com.technonext.tripfinder.service.integration.impl.PushNotificationServiceImpl;
import com.technonext.tripfinder.service.internal.RadiusCalculator;
import com.technonext.tripfinder.service.internal.TripTrackerCancellationService;
import com.technonext.tripfinder.service.trip.track.impl.TripTrackerServiceImpl;
import com.technonext.tripfinder.utils.DateTimeUtils;
import com.technonext.tripfinder.utils.DistanceCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.technonext.tripfinder.constants.status_dictionary.CancellationReasonStatusDictionary.TRIP_CANCEL_DUMMY_DATA_ERROR;
import static com.technonext.tripfinder.constants.status_dictionary.TripTrackerStatusDictionary.UPDATE_TRIP_NOT_FOUND_ERROR;

/**
 * Implementation of TripTrackerCancellationService.
 * Handles both GET radius API and POST cancel trip API.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TripTrackerCancellationServiceImpl implements TripTrackerCancellationService {

    private final CancellationRuleEngine ruleEngine;
    private final NotificationService notificationService;
    private final List<RadiusCalculator> radiusCalculators;
    private final TripTrackerRepository tripTrackerRepository;
    private final TripParticipantStatusCache tripParticipantStatusCache;
    private final ObjectMapper objectMapper;
    // TODO: Inject TripRepository when available

    private Map<RadiusType, RadiusCalculator> calculatorMap;
    private final TripCancellationFeeRepository tripCancellationFeeRepository;
    private final PushNotificationServiceImpl pushNotificationService;
    private final SecurityUtils securityUtils;
    private final TripTrackerServiceImpl tripTrackerService;
    private final FareService fareService;

    /**
     * Post-construct initialization to build calculator map
     */
    @jakarta.annotation.PostConstruct
    private void init() {
        calculatorMap = radiusCalculators.stream()
                .collect(Collectors.toMap(
                        RadiusCalculator::supports,
                        Function.identity()
                ));
        log.info("Initialized TripTrackerCancellationService with {} calculators: {}",
                calculatorMap.size(), calculatorMap.keySet());
    }

    @Override
    public TripTrackerRadiusResponseDTO getRadii(TripTrackerRadiusRequestDTO request) {
        log.info("Calculating radii for trip: {}", request.getTripId());

        try {
            LatLng startLocation = getStartLocation(request.getTripId()); // Fetch from DB
            LatLng currentLocation = request.getCurrentLocation();
            LatLng pickupLocation = request.getPickupLocation();
            Double distanceTravelled = request.getDistanceTravelled();
            Double totalDistance = request.getTotalDistance();

            // Calculate all three radii
            double arrivedRadius = calculateRadius(
                    RadiusType.ARRIVED,
                    startLocation,
                    currentLocation,
                    pickupLocation,
                    distanceTravelled,
                    totalDistance
            );

            double nearbyRadius = calculateRadius(
                    RadiusType.NEARBY,
                    startLocation,
                    currentLocation,
                    pickupLocation,
                    distanceTravelled,
                    totalDistance
            );

            double cancelRadius = calculateRadius(
                    RadiusType.CANCEL,
                    startLocation,
                    currentLocation,
                    pickupLocation,
                    distanceTravelled,
                    totalDistance
            );

            log.info("Calculated radii for trip {}: arrived={}m, nearby={}m, cancel={}m",
                    request.getTripId(), arrivedRadius, nearbyRadius, cancelRadius);

            return TripTrackerRadiusResponseDTO.builder()
                    .tripId(request.getTripId())
                    .arrivedRadius(arrivedRadius)
                    .nearbyRadius(nearbyRadius)
                    .cancelRadius(cancelRadius)
                    .message("Radii calculated successfully")
                    .build();

        } catch (Exception e) {
            log.error("Error calculating radii for trip: {}", request.getTripId(), e);

            return TripTrackerRadiusResponseDTO.builder()
                    .tripId(request.getTripId())
                    .message("Failed to calculate radii: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public TripTrackerCancelResponseDTO cancelTrip(String tripId, TripTrackerCancelRequestDTO request) {
        log.info("Processing cancellation request for trip: {} by {}",
                tripId, request.getCancelledBy());

        try {
            // Step 1: Gather trip data and prepare context
            CancellationContext context = buildCancellationContext(tripId, request);

            // Step 2: Validate cancellation via rule engine
            ValidationResult validationResult = ruleEngine.validateCancellation(context);

            // Step 3: If cancellation denied, return response
            if (!validationResult.isCancellationAllowed()) {
                log.warn("Cancellation denied for trip: {}. Reason: {}",
                        tripId, validationResult.getMessage());

                return TripTrackerCancelResponseDTO.builder()
                        .tripId(tripId)
                        .cancellationAllowed(false)
                        .cancellationFeeApplicable(false)
                        .message("Cancellation denied")
                        .reason(validationResult.getMessage())
                        .build();
            }

            // Step 4: Cancellation allowed - execute side effects
            executeCancellation(tripId, request, validationResult);

            // Step 5: Return success response
            log.info("Cancellation successful for trip: {}. Fee applicable: {}",
                    tripId, validationResult.isChargeCancellationFee());

            if (validationResult.isChargeCancellationFee()) {
                logCancellationFee(tripId);
            }

            return TripTrackerCancelResponseDTO.builder()
                    .tripId(tripId)
                    .cancellationAllowed(true)
                    .cancellationFeeApplicable(validationResult.isChargeCancellationFee())
                    .message("Trip cancelled successfully")
                    .reason(validationResult.getMessage())
                    .build();

        } catch (Exception e) {
            log.error("Error processing cancellation for trip: {}", tripId, e);

            return TripTrackerCancelResponseDTO.builder()
                    .tripId(tripId)
                    .cancellationAllowed(false)
                    .cancellationFeeApplicable(false)
                    .message("Cancellation failed due to system error")
                    .reason(e.getMessage())
                    .build();
        }
    }

    /**
     * Calculate a specific radius type
     */
    private double calculateRadius(
            RadiusType radiusType,
            LatLng startLocation,
            LatLng currentLocation,
            LatLng pickupLocation,
            Double distanceTravelled,
            Double totalDistance
    ) {
        RadiusCalculator calculator = calculatorMap.get(radiusType);

        if (calculator == null) {
            log.error("No calculator found for RadiusType: {}", radiusType);
            throw new IllegalStateException("No calculator available for radius type: " + radiusType);
        }

        return calculator.calculateRadius(
                startLocation,
                currentLocation,
                pickupLocation,
                distanceTravelled,
                totalDistance
        );
    }

    private CancellationContext buildCancellationContext(
            String tripId,
            TripTrackerCancelRequestDTO request
    ) {
        log.debug("Building cancellation context for trip: {}", tripId);

        // Fetch trip data
        LatLng startLocation = getStartLocation(tripId);
        TripStatus currentStatus = getTripStatus(tripId);
        LocalDateTime driverArrivalTime = getDriverArrivalTime(tripId);

        LatLng currentLocation = request.getCurrentLocation();
        LatLng pickupLocation = request.getPickupLocation();

        // Calculate current distance to pickup
        double currentDistance = DistanceCalculator.calculateDistance(
                currentLocation,
                pickupLocation
        );

        // Calculate distance travelled and total distance
        Double distanceTravelled = null;
        Double totalDistance = null;

        if (startLocation != null && startLocation.getLatitude() != null
                && startLocation.getLongitude() != null) {
            // Calculate total journey distance (start → pickup)
            totalDistance = DistanceCalculator.calculateDistance(startLocation, pickupLocation);

            // Calculate distance travelled (start → current)
            distanceTravelled = DistanceCalculator.calculateDistance(startLocation, currentLocation);

            log.debug("Calculated distances - Total: {}m, Travelled: {}m, Remaining: {}m",
                    totalDistance, distanceTravelled, totalDistance - distanceTravelled);
        } else {
            log.warn("Start location not available for trip: {}. Cannot calculate travel progress.", tripId);
        }

        // Calculate ALL THREE radii using calculators
        double arrivedRadius = calculateRadius(
                RadiusType.ARRIVED,
                startLocation,
                currentLocation,
                pickupLocation,
                distanceTravelled,
                totalDistance
        );

        double nearbyRadius = calculateRadius(
                RadiusType.NEARBY,
                startLocation,
                currentLocation,
                pickupLocation,
                distanceTravelled,
                totalDistance
        );

        double cancelRadius = calculateRadius(
                RadiusType.CANCEL,
                startLocation,
                currentLocation,
                pickupLocation,
                distanceTravelled,
                totalDistance
        );

        // Calculate waiting time
        Long waitingTimeMinutes = calculateWaitingTime(driverArrivalTime);

        // Build context with all data
        return CancellationContext.builder()
                .tripId(tripId)
                .cancelledBy(request.getCancelledBy())
                .currentTripStatus(currentStatus)
                .startLocation(startLocation)              // NEW
                .currentLocation(currentLocation)
                .pickupLocation(pickupLocation)
                .currentToPickupDistance(currentDistance)
                .distanceTravelled(distanceTravelled)      // NEW
                .totalDistance(totalDistance)              // NEW
                .arrivedRadiusMeters(arrivedRadius)
                .nearbyRadiusMeters(nearbyRadius)
                .cancelRadiusMeters(cancelRadius)
                .driverArrivalTime(driverArrivalTime)
                .cancellationRequestTime(LocalDateTime.now())
                .waitingTimeInMinutes(waitingTimeMinutes)
                .cancellationReason(request.getCancellationReason())
                .build();
    }

    /**
     * Execute cancellation side effects: notifications and DB updates
     */
    private void executeCancellation(
            String tripId,
            TripTrackerCancelRequestDTO request,
            ValidationResult validationResult
    ) {
        log.debug("Executing cancellation side effects for trip: {}", tripId);

        // TODO: Get driver and rider IDs from trip data
        String driverId = getDriverId(tripId);
        String riderId = getRiderId(tripId);
        TripTracker tripTracker = tripTrackerRepository.findByTripId(tripId);
        // Publish Kafka events (async)
        notificationService.publishTripCancelled(
                tripId,
                request.getCancelledBy().name(),
                request.getCancellationReason(),
                validationResult.isChargeCancellationFee(),
                driverId,
                riderId,
                tripTracker
        );

        // Publish trip status update using TripEventsKafkaMessageDTO
        notificationService.publishTripStatusUpdate(
                tripId,
                riderId, // userId
                driverId,
                TripStatus.CANCELLED,
                tripTracker
        );

        // TODO: Update trip status in database
        updateTripStatus(tripId, TripStatus.CANCELLED, request);
    }

    // ============================================
    // TODO: Replace these stubs with actual repository calls
    // ============================================

    private LatLng getStartLocation(String tripId) {
        TripTracker tripTracker = tripTrackerRepository.findByTripId(tripId);
        Double lat = null;
        Double lng = null;
        if (tripTracker != null) {
            if (tripTracker.getDriverCurrentLat() != null) {
                lat = tripTracker.getDriverCurrentLat();
            }
            if (tripTracker.getDriverCurrentLng() != null) {
                lng = tripTracker.getDriverCurrentLng();
            }
        }
        // This should return the driver's location when the trip was paired/started
        log.debug("TODO: Fetch start location from DB for trip: {}", tripId);
        return LatLng.builder()
                .latitude(lat)
                .longitude(lng)
                .build(); // Dummy - will fall back to distanceTravelled/totalDistance in calculators
    }

    private TripStatus getTripStatus(String tripId) {
        TripTracker tripTracker = tripTrackerRepository.findByTripId(tripId);
        if (tripTracker != null && tripTracker.getStatus() != null) {
            return tripTracker.getStatus();
        }
        log.debug("TODO: Fetch trip status from DB for trip: {}", tripId);
        throw new NotFoundException(
                TRIP_CANCEL_DUMMY_DATA_ERROR.getStatusCode(),
                TRIP_CANCEL_DUMMY_DATA_ERROR.getMessage()
        ); // Dummy data
    }

    private String getDriverId(String tripId) {
        TripTracker tripTracker = tripTrackerRepository.findByTripId(tripId);
        if (tripTracker != null && tripTracker.getPairedDriverId() != null) {
            return tripTracker.getPairedDriverId();
        }
        log.debug("TODO: Fetch driver ID from DB for trip: {}", tripId);
        throw new NotFoundException(
                TRIP_CANCEL_DUMMY_DATA_ERROR.getStatusCode(),
                TRIP_CANCEL_DUMMY_DATA_ERROR.getMessage()
        ); // Dummy data
    }

    private String getRiderId(String tripId) {
        TripTracker tripTracker = tripTrackerRepository.findByTripId(tripId);
        if (tripTracker != null && tripTracker.getUserId() != null) {
            return tripTracker.getUserId();
        }
        // TODO: tripRepository.findById(tripId).getRiderId()
        log.debug("TODO: Fetch rider ID from DB for trip: {}", tripId);
        throw new NotFoundException(
                TRIP_CANCEL_DUMMY_DATA_ERROR.getStatusCode(),
                TRIP_CANCEL_DUMMY_DATA_ERROR.getMessage()
        ); // Dummy data
    }

    private LocalDateTime getDriverArrivalTime(String tripId) {
        TripTracker tripTracker = tripTrackerRepository.findByTripId(tripId);
        // TODO: tripRepository.findById(tripId).getDriverArrivalTime()
        log.debug("TODO: Fetch driver arrival time from DB for trip: {}", tripId);
        return null; // Dummy - means driver hasn't arrived yet
    }

    private Long calculateWaitingTime(LocalDateTime arrivalTime) {
        if (arrivalTime == null) {
            return 0L; // Driver hasn't arrived yet
        }

        long minutes = java.time.Duration.between(arrivalTime, LocalDateTime.now()).toMinutes();
        return Math.max(0, minutes);
    }

    private void updateTripStatus(String tripId, TripStatus newStatus, TripTrackerCancelRequestDTO request) {
        // TODO: tripRepository.updateTripStatus(tripId, newStatus)
        TripTracker tripTracker = tripTrackerRepository.findByTripId(tripId);
        if (tripTracker == null) {
            throw new NotFoundException(
                    UPDATE_TRIP_NOT_FOUND_ERROR.getStatusCode(),
                    UPDATE_TRIP_NOT_FOUND_ERROR.getMessage() + tripId
            );
        } else {
            tripTracker.setStatus(newStatus);
            tripTracker.setCancelledBy(request.getCancelledBy()); //TODO: add this field in entity
            tripTracker.setCancelReason(request.getCancellationReason());
            tripTracker.setCancelledAt(DateTimeUtils.createInstantNow());
            tripTrackerRepository.save(tripTracker);

            //clear cache
            tripParticipantStatusCache.setTripRequestCancelled(tripTracker.getTripRequestId());
            tripParticipantStatusCache.removeTripRequestIdByPairedUser(tripTracker.getUserId());
            tripParticipantStatusCache.clearAll(tripTracker.getTripRequestId());
            tripParticipantStatusCache.clearForwardDispatchCache(tripTracker.getPairedDriverId());


            // For User Push Notification
            NotificationEvent notificationEventUser = pushNotificationService.buildPushNotificationEvent(
                    Channel.PUSH,
                    tripTracker.getUserId(),
                    PushNotificationTemplate.TRIP_CANCELLED.getTitle(),
                    PushNotificationTemplate.TRIP_CANCELLED.getBody(),
                    null,
                    ReceiverType.USER,
                    ActionType.TRIP_CANCELLED
            );

            pushNotificationService.publishPushNotification(notificationEventUser);


            // For Driver Push Notification
            NotificationEvent notificationEventDriver = pushNotificationService.buildPushNotificationEvent(
                    Channel.PUSH,
                    tripTracker.getPairedDriverId(),
                    PushNotificationTemplate.USER_CANCELLED_TRIP_AFTER_TAG.getTitle(),
                    PushNotificationTemplate.USER_CANCELLED_TRIP_AFTER_TAG.getBody(),
                    null,
                    ReceiverType.DRIVER,
                    ActionType.TRIP_USER_CANCELLED_TRIP_AFTER_TAG
            );

            pushNotificationService.publishPushNotification(notificationEventDriver);


        }
        // TODO: tripRepository.saveCancellationDetails(tripId, ...)
        log.debug("TODO: Update trip status in DB to {} for trip: {}", newStatus, tripId);
    }

    private void logCancellationFee(String tripId) {
        TripTracker tripTracker = tripTrackerRepository.findByTripId(tripId);
        if (tripTracker == null) {
            throw new NotFoundException(
                    UPDATE_TRIP_NOT_FOUND_ERROR.getStatusCode(),
                    UPDATE_TRIP_NOT_FOUND_ERROR.getMessage() + tripId
            );
        }
        log.info("Logging cancellation fee for trip: {}", tripId);

        try {

            CancellationFeeServiceDetails cancellationFeeServiceDetails = prepareCancellationFeeServiceDetails(tripTracker);

            TripCancellationFee tripCancellationFee = new TripCancellationFee();
            tripCancellationFee.setTripId(tripId);
            tripCancellationFee.setTripRequestId(tripTracker.getTripRequestId());
            tripCancellationFee.setTripSearchId(tripTracker.getTripSearchId());
            tripCancellationFee.setUserId(tripTracker.getUserId());
            tripCancellationFee.setPairedDriverId(tripTracker.getPairedDriverId());
            tripCancellationFee.setCancellationFeeStatus(CancellationFeeStatus.PENDING);
            tripCancellationFee.setServiceDetails(objectMapper.writeValueAsString(cancellationFeeServiceDetails));
            log.info("Cancellation fee logged successfully for trip: {}", tripId);

            CancellationAmountRequestDTO cancellationAmountRequestDTO = CancellationAmountRequestDTO.builder()
                    .tripId(tripId)
                    .cancellationFeeServiceDetails(cancellationFeeServiceDetails)
                    .userId(tripTracker.getUserId())
                    .driverId(tripTracker.getPairedDriverId())
                    .build();

            CancellationAmountResponseDTO cancellationAmountResponseDTO = getCancellationFee(cancellationAmountRequestDTO);

            BigDecimal cancellationFee = BigDecimal.valueOf(0.00);

            if (cancellationAmountResponseDTO != null) {
                cancellationFee = cancellationAmountResponseDTO.getCancellationFee() != null ?
                        cancellationAmountResponseDTO.getCancellationFee() : BigDecimal.valueOf(0.00);
            }

            tripCancellationFee.setCancellationFee(cancellationFee);

            tripCancellationFeeRepository.save(tripCancellationFee);

            log.info("Cancellation fee calculated successfully for trip: {} with amount {}", tripId, cancellationFee);

        } catch (JsonProcessingException e) {
            log.warn("Error logging cancellation fee for trip: {}", tripId, e);
        }

    }

    private CancellationAmountResponseDTO getCancellationFee(CancellationAmountRequestDTO cancellationAmountRequestDTO) {
        try {
            return fareService.calculateCancellationFee(cancellationAmountRequestDTO, securityUtils.getCurrentAccessTokenWithBearerPrefix());
        } catch (Exception e) {
            log.warn("Error calculating cancellation fee for trip: {}", cancellationAmountRequestDTO.getTripId(), e);
            return null;
        }
    }

    private CancellationFeeServiceDetails prepareCancellationFeeServiceDetails(TripTracker tripTracker) {
        ZoneInfoDTO zoneInfo = new ZoneInfoDTO();

        List<TripTrackerLocation> locations = tripTracker.getLocations();

        tripTrackerService.populateZoneInfo(locations, zoneInfo, securityUtils.getCurrentAccessTokenWithBearerPrefix());

        TripTracker.ServiceDetailsSearch serviceDetailsSearch = tripTracker.getService();

        Optional<CityCountryInfo> pickupInfo =
                tripTrackerService.extractCityCountry(zoneInfo.getPickup(), serviceDetailsSearch.getServiceType());

        return CancellationFeeServiceDetails.builder()
                .countryCode(pickupInfo.isPresent() ? pickupInfo.get().getCountryCode() : "")
                .cityCode(pickupInfo.isPresent() ? pickupInfo.get().getCityCode() : "")
                .serviceType(serviceDetailsSearch.getServiceType())
                .serviceOption(serviceDetailsSearch.getServiceOption())
                .bookingType(serviceDetailsSearch.getBookingType())
                .scheduleType(serviceDetailsSearch.getScheduleType())
                .serviceCategory(serviceDetailsSearch.getServiceCategory())
                .tripType(serviceDetailsSearch.getTripType())
                .build();
    }
}