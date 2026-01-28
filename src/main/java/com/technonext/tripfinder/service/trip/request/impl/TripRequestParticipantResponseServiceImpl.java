package com.technonext.tripfinder.service.trip.request.impl;

import com.technonext.tripfinder.cache.service.TripParticipantStatusCache;
import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.exception.BusinessValidationException;
import com.technonext.tripfinder.exception.NotFoundException;
import com.technonext.tripfinder.mapper.EtaWithPolylineRequestConverter;
import com.technonext.tripfinder.mapper.TripTrackerConverter;
import com.technonext.tripfinder.model.dto.request.*;
import com.technonext.tripfinder.model.dto.response.DriverInfoResponseDTO;
import com.technonext.tripfinder.model.dto.response.EtaWithPolylineResponseDTO;
import com.technonext.tripfinder.model.dto.response.UserDetailsResponse;
import com.technonext.tripfinder.model.entity.*;
import com.technonext.tripfinder.orchestration.strategy.driver_info.DriverIdEnricherStrategy;
import com.technonext.tripfinder.publishers.SearchDriverDecisionPublisher;
import com.technonext.tripfinder.publishers.impl.TripEventsPublisherImpl;
import com.technonext.tripfinder.repository.TripRequestRepository;
import com.technonext.tripfinder.repository.TripResponseRepository;
import com.technonext.tripfinder.repository.TripTrackerRepository;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.integration.ChatService;
import com.technonext.tripfinder.service.integration.EtaService;
import com.technonext.tripfinder.service.integration.UserService;
import com.technonext.tripfinder.service.integration.impl.PushNotificationServiceImpl;
import com.technonext.tripfinder.service.trip.request.TripRequestParticipantResponseService;
import com.technonext.tripfinder.utils.DateTimeUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

import static com.technonext.tripfinder.constants.status_dictionary.TripRequestStatusDictionary.*;

@Service
@Primary
@RequiredArgsConstructor
@Slf4j
public class TripRequestParticipantResponseServiceImpl implements TripRequestParticipantResponseService {

    private final EtaService etaService;
    private final UserService userService;
    private final TripParticipantStatusCache tripParticipantStatusCache;
    private final TripRequestRepository tripRequestRepository;
    private final TripResponseRepository tripResponseRepository;
    private final TripEventsPublisherImpl tripEventsPublisher;
    private final TripTrackerRepository tripTrackerRepository;
    private final SearchDriverDecisionPublisher searchDriverDecisionPublisher;
    private final DriverIdEnricherStrategy driverIdEnricherStrategy;

    private final PushNotificationServiceImpl pushNotificationService;
    private final ChatService chatService;
    private final SecurityUtils securityUtils;

    @Value("${tripfinder.service.calculate-on-type-only}")
    private boolean calculateOnTypeOnly;

    private final String CLASS_NAME = this.getClass().getSimpleName();

    @Override
    @Transactional
    public void handleParticipantResponse(ParticipantStatusRequestDTO request) {

        String token = tripParticipantStatusCache.getTokenByTripRequestId(request.getTripRequestId());
        final String method = "handleParticipantResponse";
        String userId = request.getParticipantId();
        String tripRequestId = request.getTripRequestId();

        log.info("{}::{} - Start. TripRequestId={}, userId={}", CLASS_NAME, method, tripRequestId, userId);

        validateStatus(request.getStatus());

        if (isDriver(request.getParticipantType())) {
            handleDriverResponse(request);
        } else if (isUser(request.getParticipantType())) {
            handleUserResponse(request,token);
        }

        log.info("{}::{} - End. TripRequestId={}, userId={}", CLASS_NAME, method, tripRequestId, userId);
    }

//    @Override
//    public void handleAcceptedBiddingEnd(SessionCompletedEvent event) {
//        Optional<TripResponse> tripResponse = tripResponseRepository.findBySessionId(event.getSessionId());
//        String tripRequestId;
//        if(tripResponse.isPresent()) {
//           tripRequestId = tripResponse.get().getClientTripRequestId();
//           TripRequest tripRequest = tripRequestRepository.findByClientTripRequestId(tripRequestId);
//           TripRequest.Fare fare = tripRequest.getTripDetails().getFare();
//           TripRequest.TripDetails tripDetails = tripRequest.getTripDetails();
//           fare.setFinalAgreedFare(event.getFinalAgreedFare().doubleValue());
//           tripDetails.setFare(fare);
//           tripRequest.setTripDetails(tripDetails);
//           tripRequestRepository.save(tripRequest);
//        } else {
//            log.warn("No TripResponse found for sessionId={}", event.getSessionId());
//        }
//    }

    private void validateStatus(String status) {
        if (!ParticipantStatus.ACCEPT.name().equalsIgnoreCase(status)
                && !ParticipantStatus.REJECT.name().equalsIgnoreCase(status)
                && !ParticipantStatus.TIMEOUT.name().equalsIgnoreCase(status)) {
            throw new BusinessValidationException(
                    INVALID_STATUS_ERROR.getStatusCode(),
                    INVALID_STATUS_ERROR.getMessage()
            );
        }
    }

    private boolean isDriver(String participantType) {
        return "driver".equalsIgnoreCase(participantType);
    }

    private boolean isUser(String participantType) {
        return "user".equalsIgnoreCase(participantType);
    }

    private void handleDriverResponse(ParticipantStatusRequestDTO request) {
        String tripRequestId = request.getTripRequestId();
        String driverId = request.getParticipantId();
        String status = request.getStatus();

        switch (ParticipantStatus.valueOf(status.toUpperCase())) {
            case ACCEPT -> {
                tripParticipantStatusCache.addAcceptedDriverByTripRequestId(tripRequestId, driverId);

                // Update TTL - keep driver in lock while waiting for rider response
                if(tripParticipantStatusCache.isDriverInForwardDispatch(driverId)) {
                    tripParticipantStatusCache.updateForwardDispatchTTL(driverId, tripRequestId);
                }

                log.info("Driver {} accepted forward dispatch for trip {} - updated TTL",
                        driverId, tripRequestId);
            }
            case REJECT -> {
                tripParticipantStatusCache.addDeclinedWithCount(tripRequestId, driverId);
                // Remove driver from forward dispatch lock
                tripParticipantStatusCache.removeDriverFromForwardDispatch(driverId);
                log.info("Driver {} declined forward dispatch for trip {} - removed from lock",
                        driverId, tripRequestId);
            }
            case TIMEOUT -> {
                tripParticipantStatusCache.addTimeoutListByTripRequestId(tripRequestId, driverId);
                // Remove driver from forward dispatch lock
                tripParticipantStatusCache.removeDriverFromForwardDispatch(driverId);
                log.info("Driver {} timed out on forward dispatch for trip {} - removed from lock",
                        driverId, tripRequestId);
            }
        }
    }

    private void handleUserResponse(ParticipantStatusRequestDTO request, String token) {
        final String method = "handleUserResponse";
        String tripRequestId = request.getTripRequestId();
        String userId = request.getParticipantId();

        log.info("{}::{} - Start. TripRequestId={}, UserId={}, Status={}",
                CLASS_NAME, method, tripRequestId, userId, request.getStatus());

        if (ParticipantStatus.ACCEPT.name().equalsIgnoreCase(request.getStatus())) {
            validateAcceptedDriverId(request);
            String driverId = request.getAcceptedDriverId();

            log.info("{}::{} - User accepted a driver. DriverId={}", CLASS_NAME, method, driverId);

            //checkDriverPairing(driverId);
            //log.info("{}::{} - Driver pairing check completed. DriverId={}", CLASS_NAME, method, driverId);

            cashDataForTripRequestAcceptByUser(tripRequestId, userId, driverId);
            log.info("{}::{} - Cash data processed for trip acceptance. TripRequestId={}, UserId={}, DriverId={}",
                    CLASS_NAME, method, tripRequestId, userId, driverId);
            logUserDriverPairing(tripRequestId, userId);


            NotificationEvent notificationEventDriver = pushNotificationService.buildPushNotificationEvent(
                    Channel.PUSH,
                    driverId,
                    PushNotificationTemplate.USER_ACCEPTED_BID.getTitle(),
                    PushNotificationTemplate.USER_ACCEPTED_BID.getBody(),
                    null,
                    ReceiverType.DRIVER,
                    ActionType.TRIP_USER_ACCEPTED_BID
            );

            pushNotificationService.publishPushNotification(notificationEventDriver);

            saveAndPublish(tripRequestId, request, token);
            log.info("{}::{} - Save and publish completed. TripRequestId={}, UserId={}", CLASS_NAME, method, tripRequestId, userId);

        } else if (ParticipantStatus.REJECT.name().equalsIgnoreCase(request.getStatus())) {
            log.info("{}::{} - User declined the driver offer. Status={}", CLASS_NAME, method, request.getStatus());
            unlockDriverForUserResponse(request, tripRequestId, "DECLINE");
        } else if (ParticipantStatus.TIMEOUT.name().equalsIgnoreCase(request.getStatus())) {
            log.info("{}::{} - User timeout the driver offer. Status={}", CLASS_NAME, method, request.getStatus());
            unlockDriverForUserResponse(request, tripRequestId, "TIMEOUT");
        } else {
            log.info("{}::{} - No driver acceptance action required. Status={}", CLASS_NAME, method, request.getStatus());
        }

    }

    private void unlockDriverForUserResponse(ParticipantStatusRequestDTO request,
                                             String tripRequestId,
                                             String action) {
        final String method = "unlockDriverForUserResponse";

        try {
            // Get the driver ID from the accepted drivers list
            Set<String> acceptedDrivers = tripParticipantStatusCache.getAcceptedDriverByTripRequestId(tripRequestId);

            if (acceptedDrivers != null && !acceptedDrivers.isEmpty()) {
                acceptedDrivers.stream()
                        .forEach(driverId -> {
                            try {
                                // Verify this driver is locked for this trip before unlocking
                                String lockedTripRequestId = tripParticipantStatusCache
                                        .getForwardDispatchTripRequestId(driverId);

                                if (tripRequestId.equals(lockedTripRequestId)) {
                                    tripParticipantStatusCache.removeDriverFromForwardDispatch(driverId);
                                    log.info("{}::{} - Unlocked driver {} from forward dispatch for {} by user on trip {}",
                                            CLASS_NAME, method, driverId, action, tripRequestId);
                                }
                            } catch (Exception e) {
                                log.error("{}::{} - Failed to unlock driver {} for {} trip {}: {}",
                                        CLASS_NAME, method, driverId, action, tripRequestId, e.getMessage());
                            }
                        });
            } else {
                log.debug("{}::{} - No accepted drivers found for {} trip {}",
                        CLASS_NAME, method, action, tripRequestId);
            }
        } catch (Exception e) {
            log.error("{}::{} - Error unlocking driver for {} trip {}: {}",
                    CLASS_NAME, method, action, tripRequestId, e.getMessage(), e);
        }
    }


    private void validateAcceptedDriverId(ParticipantStatusRequestDTO request) {
        if (request.getAcceptedDriverId() == null || request.getAcceptedDriverId().isEmpty()) {
            throw new BusinessValidationException(
                    USER_ACTION_REQUIRED_ERROR.getStatusCode(),
                    USER_ACTION_REQUIRED_ERROR.getMessage()
            );
        }
    }

    private void checkDriverPairing(String driverId) {
        Boolean isPaired = tripParticipantStatusCache.isPairedDriver(driverId);
        if (Boolean.TRUE.equals(isPaired)) {
            throw new BusinessValidationException(
                    DRIVER_ALREADY_PAIRED_ERROR.getStatusCode(),
                    DRIVER_ALREADY_PAIRED_ERROR.getMessage()
            );
        }
    }

    private void logUserDriverPairing(String tripRequestId, String userId) {
        String driver = tripParticipantStatusCache.getPairedDriverByTripRequestId(tripRequestId);
        if (driver != null && !driver.isEmpty()) {
            log.info("User {} paired with driver {} for tripRequestId {}", userId, driver, tripRequestId);
        }
    }

    @Transactional
    public void saveAndPublish(String tripRequestId, ParticipantStatusRequestDTO request, String token) {

        TripRequest tripRequest = loadTripRequest(tripRequestId);
        String userId = request.getParticipantId();
        String driverId = request.getAcceptedDriverId();
        DriverLocation driverLocation = findDriverLocation(tripRequest, driverId);

        String tripId = UUID.randomUUID().toString();
        TripEventsKafkaMessageDTO dto = null;
        TripStatus tripStatus;
        ScheduleType scheduleType = tripRequest.getTripDetails().getService().getScheduleType();


        if (scheduleType == ScheduleType.ON_DEMAND) {
            tripStatus = TripStatus.GO_TO_PICKUP;
            dto = buildTripEventsDto(tripRequestId, userId, driverId, tripStatus, tripId);
            handleOnDemandTrip(dto, tripRequest, driverLocation, token, request);
        } else {
            tripStatus = TripStatus.PAIRED;
        }

        tripRequest.setStatus(TripRequestStatus.ACCEPT);
        tripRequest.setPairedDriverId(driverLocation.getDriverId());
        tripRequest.setPairedDriverName(driverLocation.getDriverName());
        TripRequest.TripDetails tripDetails = tripRequest.getTripDetails();
        TripRequest.Fare fare = tripRequest.getTripDetails().getFare();
        fare.setFinalAgreedFare(request.getFinalAgreedFare());
        tripDetails.setFare(fare);
        tripRequest.setTripDetails(tripDetails);

        tripRequestRepository.save(tripRequest);
        // Save trip track
        saveTripTrack(userId, driverId, tripId, tripRequest, tripStatus, dto, token);

        publishEvents(tripRequestId, dto, scheduleType);
    }

    private TripRequest loadTripRequest(String tripRequestId) {
        return tripRequestRepository.findByClientTripRequestId(tripRequestId);
    }

    private TripEventsKafkaMessageDTO buildTripEventsDto(String tripRequestId, String userId, String driverId, TripStatus status, String tripId) {
        return TripEventsKafkaMessageDTO.builder()
                .tripId(tripId)
                .tripRequestId(tripRequestId)
                .userId(userId)
                .driverId(driverId)
                .tripStatus(status)
                .build();
    }

    private DriverLocation findDriverLocation(TripRequest trip, String driverId) {
        return trip.getDriversLocation()
                .stream()
                .filter(d -> d.getDriverId().equalsIgnoreCase(driverId))
                .findFirst()
                .orElse(null);
    }

    private boolean isOnDemand(TripRequest tripRequest) {
        return tripRequest.getTripDetails().getService().getScheduleType() == ScheduleType.ON_DEMAND;
    }

    private void handleOnDemandTrip(TripEventsKafkaMessageDTO dto,
                                    TripRequest tripRequest,
                                    DriverLocation driverLocation,
                                    String token, ParticipantStatusRequestDTO request) {
        // Enrich Driver Info
        List<DriverInfoResponseDTO> driverInfo = driverIdEnricherStrategy.enrichAndExtractIds(List.of(driverLocation.getDriverId()), token);
        DriverInfoResponseDTO driver = null;
        if(driverInfo != null && !driverInfo.isEmpty()){
            driver = driverInfo.getFirst();
        }else{
            throw new NotFoundException(
                    DRIVER_NO_FOUND_BY_THIS_ID.getMessage() + driverLocation.getDriverId(),
                    DRIVER_NO_FOUND_BY_THIS_ID.getStatusCode());
        }

        List<TripEventsKafkaMessageDTO.RouteNameDTO> routeNameDTOS = mapLocationsToRouteNames(tripRequest.getLocations());

        PolylineRequestDTO polylineRequest = buildPolylineRequest(tripRequest, driverLocation);

        ServiceCriteriaDTO service = new ServiceCriteriaDTO();
        BeanUtils.copyProperties(tripRequest.getTripDetails().getService(), service);

        EtaWithPolylineRequestDTO etaRequest =
                EtaWithPolylineRequestConverter.toDto(polylineRequest, service);

        // Calculate ETA with polyline from eta service
        EtaWithPolylineResponseDTO etaResp =
                etaService.calculateEtaWithPolyline(etaRequest);

        TripEventsKafkaMessageDTO.ETA eta = TripEventsKafkaMessageDTO.ETA.builder()
                .timeUnit(etaResp.getTimeUnit())
                .distanceUnit(etaResp.getDistanceUnit())
                .pickUpEta(etaResp.getDuration())
                .pickUpDistance(etaResp.getDistance())
                .build();

        List<TripTrackerLocationDTO> locations = new ArrayList<>();
        tripRequest.getLocations().forEach( l -> {
            TripTrackerLocationDTO loc = new TripTrackerLocationDTO();
            BeanUtils.copyProperties(l, loc);
            locations.add(loc);
        });

        UserDetailsResponse userInfo = getUserInfoByUserId(dto.getUserId());

        dto.setRoutesName(routeNameDTOS);
        dto.setEta(eta);
        dto.setEtaWithPolyline(etaResp);
        dto.setFinalAgreedFare(request.getFinalAgreedFare());
        dto.setAssignedVehicle(VehicleDTO.builder()
                .serviceType(driverLocation.getAssignedVehicle().getServiceType())
                .serviceOption(driverLocation.getAssignedVehicle().getServiceOption())
                .name(driverLocation.getAssignedVehicle().getVehicleName())
                .brand(driverLocation.getAssignedVehicle().getVehicleBrand())
                .model(driverLocation.getAssignedVehicle().getVehicleModel())
                .color(driverLocation.getAssignedVehicle().getVehicleColor())
                .year(driverLocation.getAssignedVehicle().getVehicleYear())
                .numberPlate(driverLocation.getAssignedVehicle().getNumberPlate())
                .build());
        dto.setLocations(locations);
        dto.setUserInfo(userInfo);
        dto.setDriverInfo(TripEventsKafkaMessageDTO.DriverInfo.builder()
                .participantId(driver.getDriverId())
                .fullName(driver.getName())
                .mobileNumber(driver.getMobileNumber())
                .rating(driver.getRating())
                .profilePicturePath(driver.getProfilePicturePath())
                .currentLatitude(driverLocation.getLatitude())
                .currentLongitude(driverLocation.getLongitude())
                .totalRide(driver.getTotalRide())
                .assignedVehicle(driver.getAssignedVehicle())
                .build());
    }

    public UserDetailsResponse getUserInfoByUserId(String userId){
        return userService.getUserDetails(Map.of("userId", userId));
        //return userService.getUserDetailsDummy(Map.of("userId", userId));
    }

    private List<TripEventsKafkaMessageDTO.RouteNameDTO> mapLocationsToRouteNames(List<TripRequestLocation> locations) {

        if (locations == null) return Collections.emptyList();

        return locations.stream()
                .filter(l -> !l.getLocationType().equals(LocationType.PICKUP))
                .map(loc -> {
                    TripEventsKafkaMessageDTO.RouteNameDTO dto = new TripEventsKafkaMessageDTO.RouteNameDTO();
                    dto.setGeocodeName(loc.getGeocodeName());
                    dto.setLocationType(
                            loc.getLocationType() != null ? loc.getLocationType().name() : null
                    );
                    dto.setStoppageOrder(loc.getStoppageOrder());
                    return dto;
                })
                .toList();
    }


    private PolylineRequestDTO buildPolylineRequest(TripRequest tripRequest, DriverLocation driverLocation) {

        PolylineRequestDTO req = new PolylineRequestDTO();

        // Set origin (driver location)
        req.setOrigin(new PolylineRequestDTO.Location(
                driverLocation.getLatitude(),
                driverLocation.getLongitude()
        ));

        // Find pickup
        tripRequest.getLocations().stream()
                .filter(l -> l.getLocationType() == LocationType.PICKUP)
                .findFirst()
                .ifPresent(pickup -> {
                    req.setDestination(new PolylineRequestDTO.Location(
                            pickup.getLatitude(),
                            pickup.getLongitude()
                    ));
                });

        return req;
    }

    private void publishEvents(String tripRequestId, TripEventsKafkaMessageDTO dto, ScheduleType scheduleType) {
        final String method = "publishEvents";
        log.info("{}::{} - Start. TripRequestId={}, ScheduleType={}", CLASS_NAME, method, tripRequestId, scheduleType);

        // Publish trip events only for ON_DEMAND to notify driver and user
        if (scheduleType == ScheduleType.ON_DEMAND) {
            tripEventsPublisher.publish(dto.getTripId(), dto);
            log.info("{}::{} - Published ON_DEMAND trip events. TripId={}", CLASS_NAME, method, dto.getTripId());
        }

        //TODO : need to publish for scheduled as well in future
        if (scheduleType == ScheduleType.SCHEDULED) {
            log.info("{}::{} - Scheduled trip. Event publishing to be implemented.", CLASS_NAME, method);
        }

        // Notify trip search to stop searching
        searchDriverDecisionPublisher.publish(
                tripRequestId,
                new TripSearchDecisionEvent(tripRequestId, false)
        );
        log.info("{}::{} - Published TripSearchDecisionEvent to stop search. TripRequestId={}",
                CLASS_NAME, method, tripRequestId);
    }

    public void saveTripTrack(String participantId,
                              String driverId,
                              String tripId,
                              TripRequest tripRequest,
                              TripStatus status,
                              TripEventsKafkaMessageDTO dto,
                              String token) {

        Instant now =  DateTimeUtils.createInstantNow();
        DriverLocation driverLocation = findDriverLocation(tripRequest, driverId);
        TripTracker tripTracker = TripTrackerConverter.toEntity(tripRequest.getClientTripRequestId(), participantId, driverId, tripId, tripRequest, status, driverLocation);
        tripTracker.setPairedAt(now);
        tripTracker.setSocketMetadata(dto);
        if (tripRequest.getTripDetails().getService().getScheduleType() == ScheduleType.ON_DEMAND) {
            tripTracker.setGotoPickUpAt(now);
        }
        tripTrackerRepository.save(tripTracker);

        //opening chat session for user and driver
        openChatSession(tripTracker, token);

    }

    private void openChatSession(TripTracker tripTracker, String token) {
        try {
            ChatSessionRequest chatSessionRequest = ChatSessionRequest.builder()
                    .tripId(tripTracker.getTripId())
                    .userA(tripTracker.getUserId())
                    .userB(tripTracker.getPairedDriverId()).build();

            chatService.chatSessionOpen(chatSessionRequest,token);
        } catch (Exception e) {
            log.warn("Error while opening chat session for user and driver. TripId={}", tripTracker.getTripId(), e);
        }
    }

    void cashDataForTripRequestAcceptByUser(String tripRequestId, String userId, String driverId) {
        tripParticipantStatusCache.addTripRequestIdByPairedDriver(tripRequestId, driverId);
        tripParticipantStatusCache.addPairedDriverByTripRequestId(tripRequestId, driverId);
        tripParticipantStatusCache.addPairedUserByTripRequestId(tripRequestId, userId);
        tripParticipantStatusCache.addPairedUserByDriverId(driverId, userId);
        tripParticipantStatusCache.addTripRequestIdByPairedUser(tripRequestId, userId);
    }
}
