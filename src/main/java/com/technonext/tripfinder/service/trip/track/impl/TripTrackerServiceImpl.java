package com.technonext.tripfinder.service.trip.track.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.tripfinder.cache.service.TripParticipantStatusCache;
import com.technonext.tripfinder.config.ExternalServiceProperties;
import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.exception.BadRequestException;
import com.technonext.tripfinder.exception.BusinessValidationException;
import com.technonext.tripfinder.exception.TripProcessingException;
import com.technonext.tripfinder.mapper.DriverStatusEndResponseConverter;
import com.technonext.tripfinder.mapper.EtaWithPolylineRequestConverter;
import com.technonext.tripfinder.mapper.FinalFareResponseConverter;
import com.technonext.tripfinder.mapper.TripEndKafkaMessageConverter;
import com.technonext.tripfinder.model.dto.*;
import com.technonext.tripfinder.model.dto.request.*;
import com.technonext.tripfinder.model.dto.response.*;
import com.technonext.tripfinder.model.entity.TripCancellationFee;
import com.technonext.tripfinder.model.entity.TripTracker;
import com.technonext.tripfinder.model.entity.TripTrackerLocation;
import com.technonext.tripfinder.publishers.TripEndPublisher;
import com.technonext.tripfinder.publishers.TripEventsPublisher;
import com.technonext.tripfinder.repository.TripCancellationFeeRepository;
import com.technonext.tripfinder.repository.TripTrackerRepository;
import com.technonext.tripfinder.service.integration.*;
import com.technonext.tripfinder.service.integration.impl.PushNotificationServiceImpl;
import com.technonext.tripfinder.service.trip.track.TripTrackerLocationService;
import com.technonext.tripfinder.service.trip.track.TripTrackerService;
import com.technonext.tripfinder.utils.CsvRoadNetworkLoader;
import com.technonext.tripfinder.utils.DateTimeUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import static com.technonext.tripfinder.constants.Constant.WALLET_SERVICE;
import static com.technonext.tripfinder.constants.status_dictionary.TripTrackerStatusDictionary.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripTrackerServiceImpl implements TripTrackerService {

    private final TripParticipantStatusCache tripParticipantStatusCache;
    private final TripTrackerRepository tripTrackerRepository;
    private final TripEventsPublisher tripEventsPublisher;
    private final FareService fareService;
    private final TripEndPublisher tripEndPublisher;
    private final EtaService etaService;
    private final TripCancellationFeeRepository tripCancellationFeeRepository;
    private final TripTrackerLocationService tripTrackerLocationService;
    private final WalletService walletService;

    private final String CLASS_NAME = this.getClass().getSimpleName();
    private final LocationService locationService;
    private final ObjectMapper objectMapper;
    private final TripTrackerCurrentStatusServiceImpl tripTrackerCurrentStatusService;
    private final TripDistanceService tripDistanceService;
    private final CsvRoadNetworkLoader csvRoadNetworkLoader;
    private final PushNotificationServiceImpl pushNotificationService;
    private final ExternalServiceProperties externalServiceProperties;
    private final ChatService chatService;


    @Override
    public void tripStatusGoToPickup(DriverStatusRequest request) {

    }

    @Override
    public void tripStatusArrived(DriverStatusRequest request) {

        final String method = "tripStatusArrived";

        log.info(
                "Start Driver {} has arrived for trip {} at location ({}, {}) at time {}",
                request.getDriverId(),
                request.getTripId(),
                request.getLatitude(),
                request.getLongitude(),
                request.getDriverTripStatus()
        );

        try {

            validateTripArrivedRequest(request);

            TripTracker tripTracker = getTripTrackerOrThrow(request.getTripId());

            String userId = tripTracker.getUserId();
            if (userId == null) {
                log.warn("No paired user found for driver {}", request.getDriverId());
                return;
            }

            if (tripTracker.getStatus().equals(TripStatus.ARRIVED)) {
                log.warn("Driver already Arrived for trip {}", request.getTripId());
                throw new BusinessValidationException(
                        DRIVER_ALREADY_ARRIVED_FOR_TRIP.getStatusCode(),
                        DRIVER_ALREADY_ARRIVED_FOR_TRIP.getMessage()
                );
            }


            TripEventsKafkaMessageDTO socketEvent =
                    notifyToWebSocket(request, tripTracker, TripStatus.ARRIVED, null);

            updateTripArrivedState(tripTracker, socketEvent);

            publishTripArrivedEvents(request, tripTracker, socketEvent);

            log.info(
                    "End Driver {} has arrived for trip {}",
                    request.getDriverId(),
                    request.getTripId()
            );

        } catch (Exception e) {
            log.error(
                    "{}::{} - trip Status Arrived failed, tripId={}",
                    CLASS_NAME,
                    method,
                    request.getTripId(),
                    e
            );

            throw e;
        }
    }

    private void validateTripArrivedRequest(DriverStatusRequest request) {

        if (!DriverTripStatus.ARRIVED.equals(request.getDriverTripStatus())) {
            throw new TripProcessingException(
                    INVALID_STATUS.getStatusCode(),
                    INVALID_STATUS.getMessage()
                            + " Required: ARRIVED , Requested: "
                            + request.getDriverTripStatus()
            );
        }

        if (request.getDriverId() == null || request.getTripId() == null) {
            throw new TripProcessingException(
                    INVALID_REQUEST.getStatusCode(),
                    INVALID_REQUEST.getMessage()
                             + " DriverId or TripId missing"
            );
        }
    }

    private void updateTripArrivedState(
            TripTracker tripTracker,
            TripEventsKafkaMessageDTO socketEvent
    ) {
        tripTracker.setStatus(TripStatus.ARRIVED);
        tripTracker.setArrivedAt(DateTimeUtils.createInstantNow());
        tripTracker.setSocketMetadata(socketEvent);
        tripTrackerRepository.save(tripTracker);
    }

    private void publishTripArrivedEvents(
            DriverStatusRequest request,
            TripTracker tripTracker,
            TripEventsKafkaMessageDTO socketEvent
    ) {

        tripEventsPublisher.publish(request.getTripId(), socketEvent);

        NotificationEvent notificationEvent =
                pushNotificationService.buildPushNotificationEvent(
                        Channel.PUSH,
                        tripTracker.getUserId(),
                        PushNotificationTemplate.DRIVER_REACHED.getTitle(),
                        PushNotificationTemplate.DRIVER_REACHED.getBody(),
                        null,
                        ReceiverType.USER,
                        ActionType.TRIP_DRIVER_REACHED
                );

        pushNotificationService.publishPushNotification(notificationEvent);
    }

    public TripEventsKafkaMessageDTO notifyToWebSocket(
            DriverStatusRequest request,
            TripTracker tripTracker,
            TripStatus status,
            FinalFareResponseDTO finalFareResponse
    ) {
        log.info("Notifying passenger that driver {} has {} for trip {}",
                request.getDriverId(), status, request.getTripId());

        TripEventsKafkaMessageDTO.TripEventsKafkaMessageDTOBuilder builder =
                baseEventBuilder(request, tripTracker, status)
                        .preWaitingTime(5); // unchanged

        TripEventsKafkaMessageDTO event = builder.build();

        if (finalFareResponse != null) {
            event.setCollectionAmount(finalFareResponse.getCollectionAmount());
            event.setUserFare(finalFareResponse.getUser());
        }

        return event;
    }

    public TripEventsKafkaMessageDTO notifyToWebSocketTripStart(
            DriverStatusRequest request,
            TripTracker tripTracker,
            TripStatus status,
            EtaWithPolylineResponseDTO etaWithPolyline,
            TripEventsKafkaMessageDTO.ETA eta,
            Integer nextStop
    ) {
        log.info("Notifying passenger that driver {} has arrived for trip {}",
                request.getDriverId(), request.getTripId());

        return baseEventBuilder(request, tripTracker, status)
                .stoppageOrder(request.getStoppageOrder())
                .nextStop(nextStop)
                .eta(eta)
                .etaWithPolyline(etaWithPolyline)
                .build();
    }

    public TripEventsKafkaMessageDTO notifyToWebSocketTripStoppage(
            DriverStatusRequest request,
            TripTracker tripTracker,
            TripStatus status,
            EtaWithPolylineResponseDTO etaWithPolyline,
            TripEventsKafkaMessageDTO.ETA eta,
            Integer nextStop
    ) {
        log.info("Notifying passenger that driver {} has arrived at stoppage {} for trip {}",
                request.getDriverId(), request.getStoppageOrder(), request.getTripId());

        return baseEventBuilder(request, tripTracker, status)
                .stoppageOrder(request.getStoppageOrder())
                .nextStop(nextStop)
                .eta(eta)
                .etaWithPolyline(etaWithPolyline)
                .newFare(tripTracker.getSocketMetadata().getNewFare())
                .build();
    }

    private TripEventsKafkaMessageDTO.TripEventsKafkaMessageDTOBuilder baseEventBuilder(
            DriverStatusRequest request,
            TripTracker tripTracker,
            TripStatus status
    ) {
        return TripEventsKafkaMessageDTO.builder()
                .tripId(request.getTripId())
                .tripRequestId(tripTracker.getTripRequestId())
                .tripSearchId(tripTracker.getTripSearchId())
                .userId(tripTracker.getUserId())
                .driverId(tripTracker.getPairedDriverId())
                .tripStatus(status)
                .finalAgreedFare(tripTracker.getFare().getFinalAgreedFare())
                .routesName(mapLocationsToRouteNames(tripTracker.getLocations()))
                .assignedVehicle(buildVehicle(tripTracker))
                .locations(buildActiveLocations(tripTracker))
                .userInfo(tripTracker.getSocketMetadata().getUserInfo())
                .driverInfo(tripTracker.getSocketMetadata().getDriverInfo());
    }

    private VehicleDTO buildVehicle(TripTracker tripTracker) {
        return VehicleDTO.builder()
                .serviceType(tripTracker.getService().getServiceType())
                .serviceOption(tripTracker.getService().getServiceOption())
                .name(tripTracker.getVehicleName())
                .brand(tripTracker.getVehicleBrand())
                .model(tripTracker.getVehicleModel())
                .color(tripTracker.getVehicleColor())
                .year(tripTracker.getVehicleYear())
                .numberPlate(tripTracker.getNumberPlate())
                .build();
    }

    private List<TripTrackerLocationDTO> buildActiveLocations(TripTracker tripTracker) {
        List<TripTrackerLocationDTO> locations = new ArrayList<>();

        tripTracker.getLocations().stream()
                .filter(TripTrackerLocation::getActive)
                .filter(l -> l.getLocationType() != LocationType.NEW_CURRENT_LOCATION)
                .forEach(l -> {
                    TripTrackerLocationDTO dto = new TripTrackerLocationDTO();
                    BeanUtils.copyProperties(l, dto);
                    locations.add(dto);
                });

        return locations;
    }

    @Override
    public void tripStatusStart(DriverStatusRequest request) {

        final String method = "tripStatusStart";

        log.info(
                "Start Driver {} has started trip request {} at location ({}, {}) at time {}",
                request.getDriverId(),
                request.getTripId(),
                request.getLatitude(),
                request.getLongitude(),
                request.getDriverTripStatus()
        );

        try {

            validateTripStartRequest(request);

            TripTracker tripTracker = getTripTrackerOrThrow(request.getTripId());

            if (tripTracker.getStatus().equals(TripStatus.START)) {
                log.warn("Driver already start for trip {}", request.getTripId());
                throw new BusinessValidationException(
                        DRIVER_ALREADY_START_FOR_TRIP.getStatusCode(),
                        DRIVER_ALREADY_START_FOR_TRIP.getMessage()
                );
            }

            TripTrackerLocation pickupLocation =
                    getActivePickupLocation(tripTracker);

            PolylineRequestDTO polylineRequest =
                    buildStartPolylineRequest(tripTracker, request);

            EtaWithPolylineResponseDTO etaResponse =
                    calculateEta(tripTracker, polylineRequest);

            Integer nextStoppage =
                    determineFirstStoppage(tripTracker);

            EtaWithPolylineResponseDTO.Route route =
                    getSegmentFromPolyline(
                            etaResponse.getRoutes(),
                            nextStoppage
                    );

            TripEventsKafkaMessageDTO.ETA eta =
                    buildEta(etaResponse, route);

            TripEventsKafkaMessageDTO socketEvent =
                    notifyTripStart(
                            request,
                            tripTracker,
                            etaResponse,
                            eta,
                            nextStoppage
                    );

            updateTripStartState(
                    tripTracker,
                    request,
                    socketEvent,
                    pickupLocation
            );

            publishTripStartEvents(
                    request,
                    tripTracker,
                    socketEvent
            );

            log.info(
                    "End Driver {} has started for trip {}",
                    request.getDriverId(),
                    request.getTripId()
            );

        } catch (Exception e) {
            log.error(
                    "{}::{} - trip Status Start failed, tripId={}",
                    CLASS_NAME,
                    method,
                    request.getTripId(),
                    e
            );

            throw e;
        }
    }

    private void validateTripStartRequest(DriverStatusRequest request) {

        if (!DriverTripStatus.START.equals(request.getDriverTripStatus())) {
            throw new TripProcessingException(
                    INVALID_STATUS.getStatusCode(),
                    INVALID_STATUS.getMessage()
                            + " Required: START , Requested: "
                            + request.getDriverTripStatus()
            );
        }

        if (request.getDriverId() == null || request.getTripId() == null) {
            throw new TripProcessingException(
                    INVALID_REQUEST.getStatusCode(),
                    INVALID_REQUEST.getMessage()
                            + " DriverId or TripId missing"
            );
        }
    }

    private TripTrackerLocation getActivePickupLocation(
            TripTracker tripTracker
    ) {
        return tripTracker.getLocations()
                .stream()
                .filter(loc ->
                        loc.getLocationType() == LocationType.PICKUP
                                && Boolean.TRUE.equals(loc.getActive())
                )
                .findFirst()
                .orElse(null);
    }

    private PolylineRequestDTO buildStartPolylineRequest(
            TripTracker tripTracker,
            DriverStatusRequest request
    ) {
        PolylineRequestDTO polylineRequest = new PolylineRequestDTO();

        PolylineRequestDTO.Location origin = new PolylineRequestDTO.Location();
        origin.setLatitude(request.getLatitude());
        origin.setLongitude(request.getLongitude());
        polylineRequest.setOrigin(origin);

        List<PolylineRequestDTO.Waypoint> waypoints = new ArrayList<>();

        tripTracker.getLocations()
                .stream()
                .filter(TripTrackerLocation::getActive)
                .forEach(location -> {

                    if (location.getLocationType() == LocationType.DROP) {
                        PolylineRequestDTO.Location destination =
                                new PolylineRequestDTO.Location();
                        destination.setLatitude(location.getLatitude());
                        destination.setLongitude(location.getLongitude());
                        polylineRequest.setDestination(destination);
                    }

                    if (location.getLocationType() == LocationType.STOPPAGE) {
                        PolylineRequestDTO.Waypoint waypoint =
                                new PolylineRequestDTO.Waypoint();

                        PolylineRequestDTO.Location stoppage =
                                new PolylineRequestDTO.Location();
                        stoppage.setLatitude(location.getLatitude());
                        stoppage.setLongitude(location.getLongitude());

                        waypoint.setStoppage(stoppage);
                        waypoint.setWaypointOrder(location.getStoppageOrder());
                        waypoints.add(waypoint);
                    }
                });

        polylineRequest.setWaypoints(waypoints);
        return polylineRequest;
    }

    private Integer determineFirstStoppage(
            TripTracker tripTracker
    ) {
        boolean hasStoppage =
                tripTracker.getLocations()
                        .stream()
                        .anyMatch(l ->
                                l.getLocationType() == LocationType.STOPPAGE
                                        && Boolean.TRUE.equals(l.getActive())
                        );

        return hasStoppage ? 1 : null;
    }

    private TripEventsKafkaMessageDTO notifyTripStart(
            DriverStatusRequest request,
            TripTracker tripTracker,
            EtaWithPolylineResponseDTO etaResponse,
            TripEventsKafkaMessageDTO.ETA eta,
            Integer nextStoppage
    ) {
        return notifyToWebSocketTripStart(
                request,
                tripTracker,
                TripStatus.START,
                etaResponse,
                eta,
                nextStoppage
        );
    }

    private void updateTripStartState(
            TripTracker tripTracker,
            DriverStatusRequest request,
            TripEventsKafkaMessageDTO socketEvent,
            TripTrackerLocation pickupLocation
    ) {
        tripTracker.setStatus(TripStatus.START);
        tripTracker.setStartedAt(DateTimeUtils.createInstantNow());
        tripTracker.setSocketMetadata(socketEvent);

        tripTrackerLocationService.completeLocation(
                request,
                pickupLocation
        );

        tripTrackerRepository.save(tripTracker);
    }

    private void publishTripStartEvents(
            DriverStatusRequest request,
            TripTracker tripTracker,
            TripEventsKafkaMessageDTO socketEvent
    ) {
        tripEventsPublisher.publish(
                request.getTripId(),
                socketEvent
        );

        NotificationEvent notificationEvent =
                pushNotificationService.buildPushNotificationEvent(
                        Channel.PUSH,
                        tripTracker.getUserId(),
                        PushNotificationTemplate.TRIP_STARTED.getTitle(),
                        PushNotificationTemplate.TRIP_STARTED.getBody(),
                        null,
                        ReceiverType.USER,
                        ActionType.TRIP_STARTED
                );

        pushNotificationService.publishPushNotification(
                notificationEvent
        );
    }

    private EtaWithPolylineResponseDTO.Route getSegmentFromPolyline(List<EtaWithPolylineResponseDTO.Route> routes, Integer stoppageOrder) {
        if (routes == null || routes.isEmpty()) {
            return null;
        }
        return routes.stream()
                .filter(s -> Objects.equals(s.getWaypointOrder(), stoppageOrder))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void tripStatusStoppages(DriverStatusRequest request) {

        final String method = "tripStatusStoppages";

        log.info(
                "At Stoppage {} Driver {} has arrived for trip request {} at location ({}, {}) at time {}",
                request.getStoppageOrder(),
                request.getDriverId(),
                request.getTripId(),
                request.getLatitude(),
                request.getLongitude(),
                request.getDriverTripStatus()
        );

        try {

            validateTripStoppageRequest(request);

            TripTracker tripTracker = getTripTrackerOrThrow(request.getTripId());

            if (tripTracker.getStatus().equals(TripStatus.STOPPAGE) &&
                    Objects.equals(tripTracker.getStoppageOrder(), request.getStoppageOrder())){
                log.warn("Driver already at stoppage for trip {}", request.getTripId());
                throw new BusinessValidationException(
                        DRIVER_ALREADY_AT_STOPPAGE_FOR_TRIP.getStatusCode(),
                        DRIVER_ALREADY_AT_STOPPAGE_FOR_TRIP.getMessage() + " : Stoppage Order: " + request.getStoppageOrder()
                );
            }

            TripTrackerLocation stoppageLocation =
                    getActiveStoppageLocation(tripTracker, request);

            PolylineRequestDTO polylineRequest =
                    buildPolylineRequest(tripTracker, request);

            EtaWithPolylineResponseDTO etaResponse =
                    calculateEta(tripTracker, polylineRequest);

            Integer nextStoppage =
                    getNextStoppage(tripTracker, request);

            EtaWithPolylineResponseDTO.Route route =
                    getRouteSegment(etaResponse, nextStoppage);

            TripEventsKafkaMessageDTO.ETA eta =
                    buildEta(etaResponse, route);

            TripEventsKafkaMessageDTO socketEvent =
                    notifyStoppage(
                            request,
                            tripTracker,
                            etaResponse,
                            eta,
                            nextStoppage
                    );

            updateAndPersistTripState(
                    tripTracker,
                    request,
                    socketEvent,
                    stoppageLocation
            );

            tripEventsPublisher.publish(request.getTripId(), socketEvent);

            cacheTripEtaState(tripTracker, etaResponse, request);

            log.info(
                    "End At Stoppage {} Driver {} has arrived for trip {}",
                    request.getStoppageOrder(),
                    request.getDriverId(),
                    request.getTripId()
            );

        } catch (Exception e) {
            log.error(
                    "{}::{} - trip Status Stoppage {} failed, tripId={}",
                    CLASS_NAME,
                    method,
                    request.getStoppageOrder(),
                    request.getTripId(),
                    e
            );

            throw e;
        }
    }

    private void validateTripStoppageRequest(DriverStatusRequest request) {

        if (!DriverTripStatus.STOPPAGE.equals(request.getDriverTripStatus())) {
            throw new TripProcessingException(
                    INVALID_STATUS.getStatusCode(),
                    INVALID_STATUS.getMessage()
                            + " Required: STOPPAGE , Requested: "
                            + request.getDriverTripStatus()
            );
        }

        if (request.getDriverId() == null || request.getTripId() == null || request.getStoppageOrder() == null) {
            throw new TripProcessingException(
                    INVALID_REQUEST.getStatusCode(),
                    INVALID_REQUEST.getMessage()
                            + " DriverId, TripId or Stoppage order missing"
            );
        }
    }

    private TripTrackerLocation getActiveStoppageLocation(
            TripTracker tripTracker,
            DriverStatusRequest request
    ) {
        return tripTracker.getLocations()
                .stream()
                .filter(loc ->
                        loc.getLocationType() == LocationType.STOPPAGE
                                && Objects.equals(
                                loc.getStoppageOrder(),
                                request.getStoppageOrder()
                        )
                                && Boolean.TRUE.equals(loc.getActive())
                )
                .findFirst()
                .orElse(null);
    }

    private PolylineRequestDTO buildPolylineRequest(
            TripTracker tripTracker,
            DriverStatusRequest request
    ) {
        PolylineRequestDTO polylineRequest = new PolylineRequestDTO();

        PolylineRequestDTO.Location origin = new PolylineRequestDTO.Location();
        origin.setLatitude(request.getLatitude());
        origin.setLongitude(request.getLongitude());
        polylineRequest.setOrigin(origin);

        List<PolylineRequestDTO.Waypoint> waypoints = new ArrayList<>();

        tripTracker.getLocations()
                .stream()
                .filter(TripTrackerLocation::getActive)
                .forEach(location -> {

                    if (location.getLocationType() == LocationType.DROP) {
                        PolylineRequestDTO.Location destination =
                                new PolylineRequestDTO.Location();
                        destination.setLatitude(location.getLatitude());
                        destination.setLongitude(location.getLongitude());
                        polylineRequest.setDestination(destination);
                    }

                    if (location.getLocationType() == LocationType.STOPPAGE
                            && location.getStoppageOrder() > request.getStoppageOrder()) {

                        PolylineRequestDTO.Waypoint waypoint =
                                new PolylineRequestDTO.Waypoint();

                        PolylineRequestDTO.Location stoppage =
                                new PolylineRequestDTO.Location();
                        stoppage.setLatitude(location.getLatitude());
                        stoppage.setLongitude(location.getLongitude());

                        waypoint.setStoppage(stoppage);
                        waypoint.setWaypointOrder(location.getStoppageOrder());
                        waypoints.add(waypoint);
                    }
                });

        polylineRequest.setWaypoints(waypoints);
        return polylineRequest;
    }

    private EtaWithPolylineResponseDTO calculateEta(
            TripTracker tripTracker,
            PolylineRequestDTO polylineRequest
    ) {
        ServiceCriteriaDTO service = new ServiceCriteriaDTO();
        BeanUtils.copyProperties(tripTracker.getService(), service);

        EtaWithPolylineRequestDTO etaRequest =
                EtaWithPolylineRequestConverter.toDto(polylineRequest, service);

        return etaService.calculateEtaWithPolyline(etaRequest);
    }

    private Integer getNextStoppage(
            TripTracker tripTracker,
            DriverStatusRequest request
    ) {
        Integer maxStoppage = getMaxStoppageOrder(tripTracker);
        return request.getStoppageOrder() < maxStoppage
                ? request.getStoppageOrder() + 1
                : null;
    }

    private EtaWithPolylineResponseDTO.Route getRouteSegment(
            EtaWithPolylineResponseDTO etaResponse,
            Integer nextStoppage
    ) {
        return getSegmentFromPolyline(etaResponse.getRoutes(), nextStoppage);
    }

    private TripEventsKafkaMessageDTO.ETA buildEta(
            EtaWithPolylineResponseDTO etaResponse,
            EtaWithPolylineResponseDTO.Route route
    ) {
        return TripEventsKafkaMessageDTO.ETA.builder()
                .timeUnit(etaResponse.getTimeUnit())
                .distanceUnit(etaResponse.getDistanceUnit())
                .dropOffEta(route.getDuration())
                .dropOffDistance(route.getDistance())
                .build();
    }

    private TripEventsKafkaMessageDTO notifyStoppage(
            DriverStatusRequest request,
            TripTracker tripTracker,
            EtaWithPolylineResponseDTO etaResponse,
            TripEventsKafkaMessageDTO.ETA eta,
            Integer nextStoppage
    ) {
        return notifyToWebSocketTripStoppage(
                request,
                tripTracker,
                TripStatus.STOPPAGE,
                etaResponse,
                eta,
                nextStoppage
        );
    }

    private void updateAndPersistTripState(
            TripTracker tripTracker,
            DriverStatusRequest request,
            TripEventsKafkaMessageDTO socketEvent,
            TripTrackerLocation stoppageLocation
    ) {
        tripTracker.setStatus(TripStatus.STOPPAGE);
        tripTracker.setStoppageOrder(request.getStoppageOrder());
        tripTracker.setSocketMetadata(socketEvent);

        tripTrackerLocationService.completeLocation(
                request,
                stoppageLocation
        );

        tripTrackerRepository.save(tripTracker);
    }

    private void cacheTripEtaState(
            TripTracker tripTracker,
            EtaWithPolylineResponseDTO etaResponse,
            DriverStatusRequest request
    ) {
        TripEtaState tripEtaState =
                tripTrackerCurrentStatusService.buildInitialState(
                        tripTracker,
                        etaResponse,
                        request.getLatitude(),
                        request.getLongitude()
                );

        tripParticipantStatusCache.addTripStateByTripId(
                tripEtaState.getTripId(),
                tripEtaState
        );
    }



    private Integer getMaxStoppageOrder(TripTracker tripTracker) {

        return tripTracker.getLocations().stream()
                .filter(TripTrackerLocation::getActive)
                .filter(l -> l.getLocationType() == LocationType.STOPPAGE)
                .map(TripTrackerLocation::getStoppageOrder)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(null);
    }

    private List<TripEventsKafkaMessageDTO.RouteNameDTO> mapLocationsToRouteNames(List<TripTrackerLocation> locations) {

        if (locations == null) return Collections.emptyList();

        return locations.stream()
                .filter(l -> !l.getLocationType().equals(LocationType.NEW_CURRENT_LOCATION)
                        && l.getActive())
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

    @Override
    @Transactional
    public DriverStatusEndResponseDTO tripStatusEnd(DriverStatusEndRequest request, String token) {

        final String method = "tripStatusEnd";
        log.info("🔔 TRIP_END received | driverId={} tripId={}",
                request.getDriverId(), request.getTripId());

        validateTripEndRequest(request);

        try {
            TripTracker tripTracker = getTripTrackerOrThrow(request.getTripId());

            if (tripTracker.getStatus().equals(TripStatus.END)){
                log.warn("Driver already end for trip {}", request.getTripId());
                throw new BusinessValidationException(
                        DRIVER_ALREADY_END_FOR_TRIP.getStatusCode(),
                        DRIVER_ALREADY_END_FOR_TRIP.getMessage()
                );
            }

            TripTrackerLocation dropLocation =
                    getActiveDropLocation(tripTracker);

            TripEndCalculationContext context =
                    calculateTripEndData(tripTracker, request, token);

            FinalFareResponseDTO finalFareResponse =
                    calculateFinalFare(tripTracker, request, context, token);

            DriverStatusEndResponseDTO response =
                    buildDriverEndResponse(tripTracker, request, finalFareResponse, context);

            TripEventsKafkaMessageDTO socketEvent =
                    notifyToWebSocket(
                            DriverStatusRequest.builder()
                                    .tripId(request.getTripId())
                                    .driverId(request.getDriverId())
                                    .build(),
                            tripTracker,
                            TripStatus.END,
                            finalFareResponse
                    );

            updateTripTrackerAfterEnd(
                    tripTracker,
                    request,
                    context,
                    finalFareResponse,
                    response,
                    dropLocation,
                    socketEvent
            );

            if (Objects.nonNull(finalFareResponse)) {
                updateCancellationFeeStatus(tripTracker.getUserId());
            }

            clearTripCaches(tripTracker, request.getDriverId());

            closeChatSession(request, token);

            publishTripEndEvents(tripTracker, request, socketEvent);

            log.info("✅ TRIP_END completed | tripId={}", request.getTripId());

            return response;

        } catch (Exception ex) {
            log.error("❌ {} failed | tripId={}", method, request.getTripId(), ex);
            throw ex;
        }
    }

    private DriverStatusEndResponseDTO buildDriverEndResponse(
            TripTracker tripTracker,
            DriverStatusEndRequest request,
            FinalFareResponseDTO finalFareResponse,
            TripEndCalculationContext context
    ) {

        return DriverStatusEndResponseConverter.toDTO(
                tripTracker,
                request,
                finalFareResponse,
                context.getFinalDropOffEta(),
                context.getFinalDropOffDistance()
        );
    }

    private void validateTripEndRequest(DriverStatusEndRequest request) {

        if (!DriverTripStatus.END.equals(request.getDriverTripStatus())) {
            throw new TripProcessingException(
                    INVALID_STATUS.getStatusCode(),
                    INVALID_STATUS.getMessage() + "Required: END , Requested: " + request.getDriverTripStatus()
            );
        }

        if (request.getDriverId() == null || request.getTripId() == null) {
            throw new TripProcessingException(
                    INVALID_REQUEST.getStatusCode(),
                    INVALID_REQUEST.getMessage() + " DriverId or TripId missing"
            );
        }
    }

    private TripTrackerLocation getActiveDropLocation(TripTracker tripTracker) {

        return tripTracker.getLocations().stream()
                .filter(loc -> loc.getLocationType() == LocationType.DROP && loc.getActive())
                .findFirst()
                .orElse(null);
    }

    private TripEndCalculationContext calculateTripEndData(
            TripTracker tripTracker,
            DriverStatusEndRequest request,
            String token
    ) {
        Instant endedAt = DateTimeUtils.createInstantNow();

        int finalEta = Math.toIntExact(
                Duration.between(tripTracker.getStartedAt(), endedAt).toMinutes()
        );

        double finalDistance =
                getCompletedDistanceByDriverForTripEnd(tripTracker, token, request);

        return new TripEndCalculationContext(endedAt, finalEta, finalDistance);
    }

    private FinalFareResponseDTO calculateFinalFare(
            TripTracker tripTracker,
            DriverStatusEndRequest request,
            TripEndCalculationContext context,
            String token
    ) {
        ZoneInfoDTO zoneInfo = new ZoneInfoDTO();
        populateZoneInfo(tripTracker, zoneInfo, token);

        FinalFareRequestDTO requestDTO =
                FinalFareResponseConverter.toDTO(
                        tripTracker,
                        tripTracker.getUserId(),
                        request,
                        tripCancellationFeeRepository,
                        zoneInfo,
                        context.getFinalDropOffEta(),
                        context.getFinalDropOffDistance()
                );

        return fareService.calculateFinalFare(requestDTO, token);
    }

    private void updateTripTrackerAfterEnd(
            TripTracker tripTracker,
            DriverStatusEndRequest request,
            TripEndCalculationContext context,
            FinalFareResponseDTO finalFareResponse,
            DriverStatusEndResponseDTO response,
            TripTrackerLocation dropLocation,
            TripEventsKafkaMessageDTO socketEvent
    ) {

        tripTracker.setStatus(TripStatus.END);
        tripTracker.setEndedAt(context.getEndedAt());

        TripTracker.ETA eta = Optional.ofNullable(tripTracker.getEta())
                .orElse(new TripTracker.ETA());
        eta.setFinalDropOffEta(context.getFinalDropOffEta());
        eta.setFinalDropOffDistance(context.getFinalDropOffDistance());
        tripTracker.setEta(eta);

        TripTracker.Fare fare = Optional.ofNullable(tripTracker.getFare())
                .orElse(new TripTracker.Fare());
        fare.setFinalFare(finalFareResponse.getCollectionAmount());
        tripTracker.setFare(fare);

        tripTracker.setFinalFareBreakdown(finalFareResponse);
        tripTracker.setTripEndResponse(response);
        tripTracker.setSocketMetadata(socketEvent);

        tripTrackerLocationService.completeLocation(
                DriverStatusRequest.builder()
                        .tripId(request.getTripId())
                        .driverId(request.getDriverId())
                        .latitude(request.getLatitude())
                        .longitude(request.getLongitude())
                        .driverTripStatus(request.getDriverTripStatus())
                        .build(),
                dropLocation
        );

        tripTrackerRepository.save(tripTracker);
    }

    private void clearTripCaches(TripTracker tripTracker, String driverId) {

        tripParticipantStatusCache.removePairedUserByDriverId(driverId);
        tripParticipantStatusCache.removeTripRequestIdByPairedUser(tripTracker.getUserId());
        tripParticipantStatusCache.clearAll(tripTracker.getTripRequestId());
        tripParticipantStatusCache.clearForwardDispatchCache(tripTracker.getPairedDriverId());
    }

    private void publishTripEndEvents(
            TripTracker tripTracker,
            DriverStatusEndRequest request,
            TripEventsKafkaMessageDTO socketEvent
    ) {

        NotificationEvent notification =
                pushNotificationService.buildPushNotificationEvent(
                        Channel.PUSH,
                        tripTracker.getUserId(),
                        PushNotificationTemplate.TRIP_FINISHED.getTitle(),
                        PushNotificationTemplate.TRIP_FINISHED.getBody(),
                        null,
                        ReceiverType.USER,
                        ActionType.TRIP_FINISHED
                );

        tripEventsPublisher.publish(request.getTripId(), socketEvent);
        pushNotificationService.publishPushNotification(notification);
        notifyToKafkaEvent(tripTracker);
    }

    @Override
    @Transactional
    public void tripStatusCashCollected(DriverStatusRequest request, String token) {

        final String method = "tripStatusCashCollected";

        log.info("🔔 CASH_COLLECTED received | driverId={} tripId={}",
                request.getDriverId(), request.getTripId());

        validateCashCollectedRequest(request);

        try {
            TripTracker tripTracker = getTripTrackerOrThrow(request.getTripId());

            TripEventsKafkaMessageDTO socketEvent =
                    notifyToWebSocket(request, tripTracker, TripStatus.CASH_COLLECTED, null);

            updateTripTrackerAfterCashCollected(tripTracker, socketEvent);

            adjustCancellationFee(tripTracker);

            // Publish AFTER DB state is safe
            tripEventsPublisher.publish(request.getTripId(), socketEvent);

            log.info("✅ CASH_COLLECTED processed successfully | tripId={}", request.getTripId());

        } catch (Exception ex) {
            log.error("❌ {} failed | tripId={}", method, request.getTripId(), ex);
            throw new TripProcessingException(
                    TRIP_STATUS_CASH_COLLECTION_ERROR.getStatusCode(),
                    TRIP_STATUS_CASH_COLLECTION_ERROR.getMessage()
            );
        }
    }

    private void validateCashCollectedRequest(DriverStatusRequest request) {

        if (!DriverTripStatus.CASH_COLLECTED.equals(request.getDriverTripStatus())) {
            throw new TripProcessingException(
                    INVALID_STATUS.getStatusCode(),
                    INVALID_STATUS.getMessage() + "Required : cash_collected , Requested: " + request.getDriverTripStatus()
            );
        }

        if (request.getDriverId() == null || request.getTripId() == null) {
            throw new TripProcessingException(
                    INVALID_REQUEST.getStatusCode(),
                    INVALID_REQUEST.getMessage() + " DriverId or TripId missing"
            );
        }
    }

    private TripTracker getTripTrackerOrThrow(String tripId) {

        TripTracker tracker = tripTrackerRepository.findByTripId(tripId);

        if (tracker == null || tracker.getUserId() == null) {
            throw new TripProcessingException(
                    NO_TRIP_TRACKER_FOUND_FOR_TRIP_ID.getStatusCode(),
                    NO_TRIP_TRACKER_FOUND_FOR_TRIP_ID.getMessage() + " " + tripId
            );
        }
        return tracker;
    }

    private void updateTripTrackerAfterCashCollected(
            TripTracker tripTracker,
            TripEventsKafkaMessageDTO socketEvent
    ) {
        tripTracker.setStatus(TripStatus.CASH_COLLECTED);
        tripTracker.setSocketMetadata(socketEvent);
        tripTracker.setRatingByDriverToUser(RatingStatus.PENDING);
        tripTracker.setRatingByUserToDriver(RatingStatus.PENDING);

        tripTrackerRepository.save(tripTracker);
    }

    private void adjustCancellationFee(TripTracker tripTracker) {

        tripCancellationFeeRepository.updateCancellationFeeStatus(
                tripTracker.getUserId(),
                CancellationFeeStatus.ADJUSTED,
                CancellationFeeStatus.IN_PROGRESS,
                DateTimeUtils.createInstantNow()
        );
    }


    private void closeChatSession(DriverStatusEndRequest request, String token) {
        try {
            ChatSessionCloseRequest chatSessionCloseRequest = ChatSessionCloseRequest.builder().tripId(request.getTripId()).build();
            chatService.chatSessionClose(chatSessionCloseRequest, token);
        } catch (Exception e) {
            log.warn("Failed to close chat session for trip {}: {}", request.getTripId(), e.getMessage());
        }
    }

    private void updateCancellationFeeStatus(String userId) {
        List<TripCancellationFee> pendingCancellationFeesByUser
                = tripCancellationFeeRepository.findAllByUserIdAndStatus(userId, CancellationFeeStatus.PENDING);

        if (!pendingCancellationFeesByUser.isEmpty()) {
            pendingCancellationFeesByUser.forEach(fee ->
                    fee.setCancellationFeeStatus(CancellationFeeStatus.IN_PROGRESS)
            );
            tripCancellationFeeRepository.saveAll(pendingCancellationFeesByUser);
        }
    }

    void notifyToKafkaEvent(TripTracker tripTracker) {
        TripTrackerDTO dto = TripEndKafkaMessageConverter.toDTO(tripTracker);
        tripEndPublisher.publish(tripTracker.getTripId(), dto);
    }

    @Override
    public List<TripTrackerDTO> tripStatus() {
        List<TripTracker> tripTrackers = tripTrackerRepository.findRunningTrip();
        return tripTrackers.stream().map(TripEndKafkaMessageConverter::toDTO).toList();
    }

    @Override
    public TripTrackerDTO getTripTrack(String tripId) {
        TripTracker tripTracker = tripTrackerRepository.findByTripId(tripId);
        return TripEndKafkaMessageConverter.toDTO(tripTracker);
    }

    private TransactionResponse createWalletTransaction(TripTracker tripTracker, String token) {
        try {
            String secretKey = externalServiceProperties.getSecretKey(WALLET_SERVICE);
            FinalFareResponseDTO finalFareResponse = tripTracker.getFinalFareBreakdown();

            // Determine balance type, flow direction, and last transaction amount
            BalanceFlow lastTransactionInfo = extractLastTransactionInfo(finalFareResponse);

            TransactionRequest transactionRequest = TransactionRequest.builder()
                    .tripId(tripTracker.getTripId())
                    .balanceType(lastTransactionInfo.getBalanceType())
                    .lastTransactionAmount(lastTransactionInfo.getAmount())
                    .flowDirection(lastTransactionInfo.getFlowDirection())
                    .paymentMethod(PaymentMethod.WALLET)
                    .reason("TRIP_COMMISSION")
                    .transactionType(TransactionType.TRIP_COMMISSION)
                    .referenceType("TRIP")
                    .referenceId(tripTracker.getTripId())
                    .serviceSource(ServiceSource.TRIP)
                    .build();

            return walletService.crateTransections(
                    List.of(transactionRequest),
                    secretKey,
                    token
            );

        } catch (Exception e) {
            log.error("Wallet transaction failed for tripId={}", tripTracker.getTripId(), e);
            return null;
        }
    }

    // Extract last transaction info from fare
    private BalanceFlow extractLastTransactionInfo(FinalFareResponseDTO finalFareResponse) {
        if (finalFareResponse == null || finalFareResponse.getDriver() == null
                || finalFareResponse.getDriver().getFinalCalculation() == null) {
            return new BalanceFlow(null, null, null);
        }

        List<FinalFareResponseDTO.Item> items = finalFareResponse.getDriver().getFinalCalculation().getItems();

        // Try "You Pay to PortYou"
        Optional<BigDecimal> payToPortYou = items.stream()
                .filter(i -> "You_Pay_to_PortYou".equalsIgnoreCase(i.getKey()))
                .map(FinalFareResponseDTO.Item::getAmount)
                .findFirst();

        if (payToPortYou.isPresent()) {
            return new BalanceFlow(BalanceType.DUE, FlowDirection.DRIVER_DUE_CASH_IN, payToPortYou.get());
        }

        // Try "PortYou Pay to You"
        Optional<BigDecimal> portYouPayToYou = items.stream()
                .filter(i -> "PortYou_Pay_to_You".equalsIgnoreCase(i.getKey()))
                .map(FinalFareResponseDTO.Item::getAmount)
                .findFirst();

        return portYouPayToYou.map(bigDecimal -> new BalanceFlow(BalanceType.DIGITAL, FlowDirection.DRIVER_DIGITAL_CASH_IN, bigDecimal)).orElseGet(() -> new BalanceFlow(null, null, null));

    }

    @Override
    public UpdateDestinationStoppageResponse updateDestinationStoppage(
            UpdateDestinationStoppageRequest request,
            String token
    ) {

        TripTracker tripTracker = getTripTracker(request.getTripId());

        validateRequest(tripTracker);

        TripTracker.ServiceDetailsSearch oldService = tripTracker.getService();

        TripTypeRequestDTO tripTypeRequestDTO = buildTripTypeRequest(request);

        List<TripTypeResponseDTO> tripType = locationService.getTripType(tripTypeRequestDTO, token);

        TripTypeResponseDTO tripTypeResponseDTO = tripType.stream()
                .filter(t -> t.getServiceType().equals(oldService.getServiceType()))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Trip type not found", "TRIP_TYPE_NOT_FOUND"));

        ServiceCriteriaDTO updatedServiceDetails = updateServiceDetails(oldService, tripTypeResponseDTO);

        EtaWithPolylineResponseDTO etaWithPolyline = calculateEtaPolyline(request, updatedServiceDetails);

        ChangeDestinationFareRequest fareRequest =
                buildFareRequest(tripTracker, updatedServiceDetails, etaWithPolyline, token);

        ChangeDestinationFareResponse fareResponse =
                fareService.calculateChangeDestinationFare(fareRequest, token);

        NotificationEvent notificationEvent = pushNotificationService.buildPushNotificationEvent(
                Channel.PUSH,
                tripTracker.getPairedDriverId(),
                PushNotificationTemplate.STOPPAGE_CHANGED.getTitle(),
                PushNotificationTemplate.STOPPAGE_CHANGED.getBody(),
                null,
                ReceiverType.DRIVER,
                ActionType.TRIP_USER_EDITED_DESTINATION
        );

        pushNotificationService.publishPushNotification(notificationEvent);

        return buildUpdateResponse(request, updatedServiceDetails, etaWithPolyline, fareResponse);
    }

    private void validateRequest(TripTracker tripTracker) {
        if (Objects.isNull(tripTracker)) {
            throw new BadRequestException("Trip Id is required", "NEED_TO_ADD_ERROR_CODE");
        }
    }

    private TripTracker getTripTracker(String tripId) {
        return tripTrackerRepository.findByTripId(tripId);
    }

    private TripTypeRequestDTO buildTripTypeRequest(UpdateDestinationStoppageRequest request) {
        return TripTypeRequestDTO.builder()
                .sourceLocation(toLatLng(request.getCurrentLocation()))
                .pickup(toLatLng(request.getCurrentLocation()))
                .drop(toLatLng(request.getDrop()))
                .destination(toLatLng(request.getDrop()))
                .stoppages(toLatLngList(request.getStoppages()))
                .build();
    }

    private ServiceCriteriaDTO updateServiceDetails(
            TripTracker.ServiceDetailsSearch oldService,
            TripTypeResponseDTO tripType
    ) {
        return ServiceCriteriaDTO.builder()
                .serviceType(oldService.getServiceType())
                .serviceOption(oldService.getServiceOption())
                .tripType(tripType.getTripType())
                .bookingType(oldService.getBookingType())
                .scheduleType(oldService.getScheduleType())
                .serviceCategory(oldService.getServiceCategory())
                .build();
    }

    @Override
    @Transactional
    public void confirmDestinationStoppage(ConfirmDestinationStoppageRequest request, String token) {
        final String method = "confirmDestinationStoppage";
        log.info("[{}] start - tripId={}", method, request.getTripId());

        validateRequest(request);

        // 1️Load TripTracker
        TripTracker tripTracker = tripTrackerRepository.findByTripId(request.getTripId());
        if (tripTracker == null) {
            log.error("[{}] TripTracker not found for tripId={}", method, request.getTripId());
            throw new BusinessValidationException(
                    TRIP_TRACKER_NOT_FOUND_ERROR.getStatusCode(),
                    TRIP_TRACKER_NOT_FOUND_ERROR.getMessage()
            );
        }

        // 2️Convert incoming locations → TripTrackerLocation entities
        List<TripTrackerLocation> updatedLocations = buildUpdatedLocations(tripTracker, request);
        List<TripTrackerLocation> locationsForAddressList = new ArrayList<>(tripTracker.getLocations().stream()
                .filter(TripTrackerLocation::getCompleted)
                .toList());
        locationsForAddressList.addAll(updatedLocations);

        // 3️Determine next stoppage order
        Integer nextStoppage = computeNextStoppage(updatedLocations);
        log.debug("[{}] nextStoppage={}", method, nextStoppage);

        // 4️Replace active locations with new ones
        tripTrackerLocationService.replaceActiveLocations(tripTracker, updatedLocations);
        log.info("[{}] Active locations replaced for tripTrackerId={}", method, tripTracker.getId());

        // 5️Build ETA object from polyline
        TripEventsKafkaMessageDTO.ETA eta = buildEtaFromPolyline(request, nextStoppage);
        TripEventsKafkaMessageDTO event = buildNotifyDestinationChange(
                request,
                tripTracker,
                tripTracker.getStatus(),
                request.getEtaWithPolyline(),
                eta,
                nextStoppage,
                locationsForAddressList
        );
        // 6️Update TripTracker metadata BEFORE notify
        //tripTracker.setFare();
        TripTracker.ServiceDetailsSearch serviceDetails = tripTracker.getService();
        serviceDetails.setTripType(request.getServiceDetails()!= null && request.getServiceDetails().getTripType() != null? request.getServiceDetails().getTripType() : serviceDetails.getTripType());
        tripTracker.setService(serviceDetails);
        tripTracker.setIsChangedLocation(true);
        tripTracker.setSocketMetadata(event);  // or event summary if needed
        tripTrackerRepository.save(tripTracker);

        log.debug("[{}] TripTracker metadata updated tripTrackerId={}", method, tripTracker.getId());

        // 7️Notify to websocket
        tripEventsPublisher.publish(request.getTripId(), event);

        TripEtaState tripEtaState =
                tripTrackerCurrentStatusService.buildInitialState(
                        tripTracker,
                        request.getEtaWithPolyline(),
                        request.getCurrentLocation().getLatitude(),
                        request.getCurrentLocation().getLongitude()
                );

        tripParticipantStatusCache.addTripStateByTripId(
                tripEtaState.getTripId(),
                tripEtaState
        );

        // Send Push Notification to Driver
        NotificationEvent notificationEvent = pushNotificationService.buildPushNotificationEvent(
                Channel.PUSH,
                tripTracker.getPairedDriverId(),
                PushNotificationTemplate.STOPPAGE_CHANGED.getTitle(),
                PushNotificationTemplate.STOPPAGE_CHANGED.getBody(),
                null,
                ReceiverType.DRIVER,
                ActionType.TRIP_USER_EDITED_DESTINATION
        );

        pushNotificationService.publishPushNotification(notificationEvent);

        log.info("[{}] completed - tripId={}", method, request.getTripId());
    }

    private void validateRequest(ConfirmDestinationStoppageRequest request) {
        if (request.getTripId() == null || request.getTripId().isBlank()) {
            log.error("TripId missing for confirm Destination/Stoppage");
            throw new IllegalArgumentException("tripId is required");
        }
        if (request.getEtaWithPolyline() == null) {
            log.warn("EtaWithPolyline missing for confirm Destination/Stoppage");
        }
    }

    private List<TripTrackerLocation> buildUpdatedLocations(
            TripTracker tracker,
            ConfirmDestinationStoppageRequest request
    ) {
        List<TripTrackerLocation> list = new ArrayList<>();

        if (request.getCurrentLocation() != null) {
            list.add(mapLocationDtoToEntity(tracker, request.getCurrentLocation(), LocationType.NEW_CURRENT_LOCATION));
        }

        if (request.getDrop() != null) {
            list.add(mapLocationDtoToEntity(tracker, request.getDrop(), LocationType.DROP));
        }

        if (request.getStoppages() != null) {
            request.getStoppages().stream()
                    .filter(Objects::nonNull)
                    .map(s -> mapLocationDtoToEntity(tracker, s, LocationType.STOPPAGE))
                    .forEach(list::add);
        }

        log.info("[{}] prepared {} updated locations", "confirmDestinationStoppage", list.size());
        return list;
    }

    private Integer computeNextStoppage(List<TripTrackerLocation> locations) {
        return locations.stream()
                .filter(l -> l.getLocationType() == LocationType.STOPPAGE)
                .filter(l -> !Boolean.TRUE.equals(l.getCompleted()))
                .map(TripTrackerLocation::getStoppageOrder)
                .filter(Objects::nonNull)
                .min(Integer::compareTo)
                .orElse(null);
    }
    private TripEventsKafkaMessageDTO.ETA buildEtaFromPolyline(
            ConfirmDestinationStoppageRequest request,
            Integer nextStop
    ) {
        EtaWithPolylineResponseDTO.Route segment = null;

        try {
            if (request.getEtaWithPolyline() != null) {
                segment = getSegmentFromPolyline(request.getEtaWithPolyline().getRoutes(), nextStop);
            }
        } catch (Exception ex) {
            log.warn("[{}] failed to extract segment: {}", "confirmDestinationStoppage", ex.getMessage());
        }

        return TripEventsKafkaMessageDTO.ETA.builder()
                .timeUnit(request.getEtaWithPolyline() != null ? request.getEtaWithPolyline().getTimeUnit() : null)
                .distanceUnit(request.getEtaWithPolyline() != null ? request.getEtaWithPolyline().getDistanceUnit() : null)
                .dropOffEta(segment != null ? segment.getDuration() : null)
                .dropOffDistance(segment != null ? segment.getDistance() : null)
                .build();
    }

    public TripEventsKafkaMessageDTO buildNotifyDestinationChange(
            ConfirmDestinationStoppageRequest request,
            TripTracker tracker,
            TripStatus status,
            EtaWithPolylineResponseDTO etaWithPolyline,
            TripEventsKafkaMessageDTO.ETA eta,
            Integer nextStop,
            List<TripTrackerLocation> locations
    ) {

        log.info("Notify passenger: destination/stoppage updated for trip {}", request.getTripId());

        List<TripEventsKafkaMessageDTO.RouteNameDTO> routeNames = mapLocationsToRouteNames(locations);

        List<TripTrackerLocationDTO> locationDTOS = locations
                        .stream()
                        .filter(l -> !l.getLocationType().equals(LocationType.NEW_CURRENT_LOCATION))
                        .map(l -> {
                            TripTrackerLocationDTO loc = new TripTrackerLocationDTO();
                            BeanUtils.copyProperties(l, loc);
                            return loc;
                        })
                        .toList();
        UserDetailsResponse userInfo = tracker.getSocketMetadata().getUserInfo();

        return TripEventsKafkaMessageDTO.builder()
                .tripId(request.getTripId())
                .tripRequestId(tracker.getTripRequestId())
                .tripSearchId(tracker.getTripSearchId())
                .userId(tracker.getUserId())
                .driverId(tracker.getPairedDriverId())
                .tripStatus(status)
                .finalAgreedFare(tracker.getFare().getFinalAgreedFare())
                .subTripStatus(TripStatus.DESTINATION_UPDATED.name())
                .nextStop(nextStop)
                .routesName(routeNames)
                .eta(eta)
                .etaWithPolyline(etaWithPolyline)
                .assignedVehicle(buildVehicleDTO(tracker))
                .newFare(request.getNewFare())
                .locations(locationDTOS)
                .userInfo(userInfo)
                .driverInfo(tracker.getSocketMetadata().getDriverInfo())
                .build();
    }

    private VehicleDTO buildVehicleDTO(TripTracker tracker) {
        return VehicleDTO.builder()
                .serviceType(tracker.getService().getServiceType())
                .serviceOption(tracker.getService().getServiceOption())
                .name(tracker.getVehicleName())
                .brand(tracker.getVehicleBrand())
                .model(tracker.getVehicleModel())
                .color(tracker.getVehicleColor())
                .year(tracker.getVehicleYear())
                .numberPlate(tracker.getNumberPlate())
                .build();
    }


    /**
     * Map LocationDTO -> TripTrackerLocation entity.
     */
    private TripTrackerLocation mapLocationDtoToEntity(TripTracker tripTracker,
                                                       LocationDTO dto,
                                                       LocationType locationType) {

        return TripTrackerLocation.builder()
                .tripTracker(tripTracker)
                .locationType(locationType)
                .latitude(dto.getLatitude())
                .longitude(dto.getLongitude())
                .address(dto.getAddress())
                .geocodeName(dto.getGeocodeName())
                .category(dto.getCategory())
                .source(dto.getSource())
                .accuracy(dto.getAccuracy())
                .placeId(dto.getPlaceId())
                .stoppageOrder(dto.getStoppageOrder())
                .build();
    }

    private EtaWithPolylineResponseDTO calculateEtaPolyline(
            UpdateDestinationStoppageRequest request,
            ServiceCriteriaDTO serviceDetails
    ) {
        EtaWithPolylineRequestDTO etaReq = mapToEtaWithPolyline(request, serviceDetails);
        return etaService.calculateEtaWithPolyline(etaReq);
    }

    private static LatLng toLatLng(LocationDTO dto) {
        return (dto == null) ? null : new LatLng(dto.getLatitude(), dto.getLongitude());
    }

    private static List<LatLng> toLatLngList(List<LocationDTO> dtos) {
        return (dtos == null)
                ? Collections.emptyList()
                : dtos.stream().map(TripTrackerServiceImpl::toLatLng).toList();
    }

    public EtaWithPolylineRequestDTO mapToEtaWithPolyline(
            UpdateDestinationStoppageRequest request,
            ServiceCriteriaDTO serviceDetails
    ) {
        return EtaWithPolylineRequestDTO.builder()
                .service(serviceDetails)
                .origin(toLocation(request.getCurrentLocation()))
                .destination(toLocation(request.getDrop()))
                .mode("DRIVE")
                .waypoints(buildWaypointList(request.getStoppages()))
                .build();
    }

    private EtaWithPolylineRequestDTO.Location toLocation(LocationDTO dto) {
        return EtaWithPolylineRequestDTO.Location.builder()
                .latitude(dto.getLatitude())
                .longitude(dto.getLongitude())
                .build();
    }

    private List<EtaWithPolylineRequestDTO.Waypoint> buildWaypointList(
            List<LocationDTO> stoppages
    ) {
        if (stoppages == null) return Collections.emptyList();

        return stoppages.stream()
                .map(st -> EtaWithPolylineRequestDTO.Waypoint.builder()
                        .stoppage(toLocation(st))
                        .waypointOrder(st.getStoppageOrder())
                        .build())
                .toList();
    }

    private ChangeDestinationFareRequest buildFareRequest(
            TripTracker tracker,
            ServiceCriteriaDTO updatedServiceDetails,
            EtaWithPolylineResponseDTO eta,
            String token) {
        AvailablePromoRulesDTO promo =
                tracker.getPromo() != null ? tracker.getPromo().getAvailablePromoRule() : null;

        ZoneInfoDTO zoneInfo = new ZoneInfoDTO();

        List<TripTrackerLocation> locations = tracker.getLocations();

        populateZoneInfo(locations, zoneInfo, token);

        double completedDistance = getCompletedDistanceByDriver(tracker, token);

        return ChangeDestinationFareRequest.builder()
                .tripId(tracker.getTripId())
                .tripSearchId(tracker.getTripSearchId())
                .timeUnit(tracker.getEta().getTimeUnit())
                .distanceUnit(tracker.getEta().getDistanceUnit())
                .userId(tracker.getUserId())
                .service(updatedServiceDetails)
                .surgeMultiplier(1.0)
                .pickupEta((double) tracker.getEta().getPickUpEta())
                .pickupDistance(tracker.getEta().getPickUpDistance())
                .plannedDropoffEta((double) tracker.getEta().getDropOffEta())
                .plannedDropoffDistance(tracker.getEta().getFinalDropOffDistance())
                .completedDistance(completedDistance)
                .completedDuration(
                        (double) Duration.between(tracker.getStartedAt(),  DateTimeUtils.createInstantNow()).toMinutes()
                )
                .newDropoffEta(eta.getDuration())
                .newDropoffDistance(eta.getDistance())
                .promoRule(promo)
                .interCityDistrictCode("") //TODO: need to get actual district code if trip type is intercity
                .zoneInfo(zoneInfo)
                .build();
    }

    private UpdateDestinationStoppageResponse buildUpdateResponse(
            UpdateDestinationStoppageRequest request,
            ServiceCriteriaDTO serviceDetails,
            EtaWithPolylineResponseDTO eta,
            ChangeDestinationFareResponse fareResponse
    ) {
        return UpdateDestinationStoppageResponse.builder()
                .tripId(request.getTripId())
                .currentLocation(request.getCurrentLocation())
                .drop(request.getDrop())
                .stoppages(request.getStoppages())
                .newFare(fareResponse.getSuggestedFare())
                .etaWithPolyline(eta)
                .serviceDetails(serviceDetails)
                .build();
    }

    public void populateZoneInfo(List<TripTrackerLocation> locations, ZoneInfoDTO zoneInfo, String token) {
        final String method = "getZoneInfo";
        try {
            if (locations == null || locations.isEmpty()) {
                log.warn("{}::{} - No locations found, skipping zone info", CLASS_NAME, method);
                return;
            }

            log.info("{}::{} - Fetching zone info from trip tracker locations", CLASS_NAME, method);

            Map<LocationType, List<TripTrackerLocation>> locationMap =
                    locations.stream()
                            .filter(loc -> Boolean.TRUE.equals(loc.getActive()))
                            .collect(Collectors.groupingBy(TripTrackerLocation::getLocationType));



            // SOURCE
            zoneInfo.setSourceLocation(
                    getZoneInfoWithOrder(getFirst(locationMap.get(LocationType.SOURCE_LOCATION)), token)
            );

            // PICKUP
            zoneInfo.setPickup(
                    getZoneInfoWithOrder(getFirst(locationMap.get(LocationType.PICKUP)), token)
            );

            // DROP
            zoneInfo.setDrop(
                    getZoneInfoWithOrder(getFirst(locationMap.get(LocationType.DROP)), token)
            );

            // DESTINATION
            zoneInfo.setDestination(
                    getZoneInfoWithOrder(getFirst(locationMap.get(LocationType.DESTINATION)), token)
            );

            if (locationMap.containsKey(LocationType.STOPPAGE)) {

                List<ZoneCityCountryResponseWithOrderDTO> stoppages =
                        locationMap.get(LocationType.STOPPAGE)
                                .stream()
                                .sorted(Comparator.comparing(
                                        TripTrackerLocation::getStoppageOrder,
                                        Comparator.nullsLast(Integer::compareTo)))
                                .map(loc -> getZoneInfoWithOrder(loc, token))
                                .filter(Objects::nonNull)
                                .collect(Collectors.toList());

                zoneInfo.setStoppages(stoppages);
            }

        } catch (Exception e) {
            log.error("{}::{} - Failed to fetch zone info", CLASS_NAME, method, e);
            // TODO: graceful fallback
        }
    }

    private ZoneCityCountryResponseWithOrderDTO getZoneInfoWithOrder(
            TripTrackerLocation location, String token) {

        if (location == null
                || location.getLatitude() == null
                || location.getLongitude() == null) {
            return null;
        }

        List<ZoneCityCountryResponseDTO.ZoneCityCountryResponse> zoneResponses =
                locationService.getZoneInfo(
                        new ZoneCityCountryRequestDTO(
                                new LatLng(location.getLatitude(), location.getLongitude())
                        ),
                        token
                );

        List<ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse> responsesWithOrder =
                new ArrayList<>();

        for (ZoneCityCountryResponseDTO.ZoneCityCountryResponse src : zoneResponses) {

            ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse target =
                    new ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse();

            // 1️⃣ Simple field
            target.setServiceType(src.getServiceType());

            // 2️⃣ Country
            if (src.getCountry() != null) {
                ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse.CountryDTO country =
                        new ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse.CountryDTO();
                BeanUtils.copyProperties(src.getCountry(), country);
                target.setCountry(country);
            }

            // 3️⃣ City
            if (src.getCity() != null) {
                ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse.CityDTO city =
                        new ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse.CityDTO();
                BeanUtils.copyProperties(src.getCity(), city);
                target.setCity(city);
            }

            // 4️⃣ Zone list
            if (src.getZoneList() != null) {
                List<ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse.ZoneDTO> zones =
                        src.getZoneList().stream()
                                .map(z -> ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse.ZoneDTO.builder()
                                        .id(z.getId())
                                        .name(z.getName())
                                        .code(z.getCode())
                                        .build())
                                .collect(Collectors.toList());

                target.setZoneList(zones);
            }
            responsesWithOrder.add(target);
        }

        ZoneCityCountryResponseWithOrderDTO result = new ZoneCityCountryResponseWithOrderDTO();
        result.setZoneCityCountryResponses(responsesWithOrder);
        result.setStoppageOrder(location.getStoppageOrder());

        return result;
    }

    private TripTrackerLocation getFirst(List<TripTrackerLocation> locations) {
        return (locations == null || locations.isEmpty()) ? null : locations.get(0);
    }

    private void populateZoneInfo(TripTracker tracker, ZoneInfoDTO zoneInfo, String token) {
        final String method = "getZoneInfo";
        try {
            log.info("{}::{} - Fetching zone info for tripId={}", CLASS_NAME, method, tracker.getTripId());
            List<TripTrackerLocation> locations = tracker.getLocations()
                    .stream()
                    .filter(TripTrackerLocation::getActive)
                    .filter(l ->
                            !l.getLocationType().equals(LocationType.NEW_CURRENT_LOCATION)
                    )
                    .toList();
            zoneInfo.setSourceLocation(getZoneInfoForLocationType(locations, LocationType.SOURCE_LOCATION, token));
            zoneInfo.setPickup(getZoneInfoForLocationType(locations, LocationType.PICKUP, token));
            zoneInfo.setDrop(getZoneInfoForLocationType(locations, LocationType.DROP, token));
            zoneInfo.setDestination(getZoneInfoForLocationType(locations, LocationType.DESTINATION, token));

            List<TripTrackerLocation> stoppageLocations = locations.stream()
                    .filter(l -> l.getLocationType() == LocationType.STOPPAGE && l.getActive())
                    .toList();

            if (!stoppageLocations.isEmpty()) {
                List<ZoneCityCountryResponseWithOrderDTO> stoppages = new ArrayList<>();
                for (TripTrackerLocation stoppage : stoppageLocations) {
                    stoppages.add(getZoneInfoWithOrder(stoppage, token));
                }
                zoneInfo.setStoppages(stoppages);
            }

            log.info("{}::{} - Zone info fetched successfully for tripId={}", CLASS_NAME, method, tracker.getTripId());
        } catch (Exception e) {
            log.error("{}::{} - Failed to fetch zone info for tripId={}", CLASS_NAME, method, tracker.getTripId(), e);
            //TODO: Handle zone info fetch failure gracefully
        }
    }

    private ZoneCityCountryResponseWithOrderDTO getZoneInfoForLocationType(List<TripTrackerLocation> locations, LocationType locationType, String token) {
        TripTrackerLocation location = locations.stream()
                .filter(l -> l.getLocationType() == locationType && l.getActive())
                .findFirst()
                .orElse(null);

        return getZoneInfoWithOrder(location, token);
    }

    private double getCompletedDistanceByDriver(TripTracker tracker, String token) {
        return tripDistanceService.calculateTripDistanceWithMapMatching(tracker.getPairedDriverId(),
                tracker.getGotoPickUpAt(),
                 DateTimeUtils.createInstantNow(),
                tracker.getTripId(),
                csvRoadNetworkLoader,
                token
        ) / 1000.0;
    }

    private double getCompletedDistanceByDriverForTripEnd(TripTracker tracker, String token, DriverStatusEndRequest driverStatusEndRequest) {

        Optional<TripTrackerLocation> tripTrackerLocation = tracker.getLocations()
                .stream()
                .filter(TripTrackerLocation::getActive)
                .filter(t -> t.getLocationType() == LocationType.PICKUP)
                .findFirst();

        Double startLatitude = null;
        Double startLongitude = null;

        if(tripTrackerLocation.isEmpty()) {
            log.warn("No pickup location found for trip {} - calculating distance without START location", tracker.getTripId());
        } else {
            startLatitude = tripTrackerLocation.get().getLatitude();
            startLongitude = tripTrackerLocation.get().getLongitude();
        }
        return tripDistanceService.calculateTripDistanceWithMapMatching(tracker.getPairedDriverId(),
                tracker.getStartedAt(),
                DateTimeUtils.createInstantNow(),
                tracker.getTripId(),
                csvRoadNetworkLoader,
                token,
                startLatitude,
                startLongitude,
                driverStatusEndRequest.getLatitude(),
                driverStatusEndRequest.getLongitude()
        ) / 1000.0;
    }

    public Optional<CityCountryInfo> extractCityCountry(
            ZoneCityCountryResponseWithOrderDTO location,
            ServiceType serviceType
    ) {
        return Optional.ofNullable(location)
                .map(ZoneCityCountryResponseWithOrderDTO::getZoneCityCountryResponses)
                .orElse(List.of())
                .stream()
                .filter(resp -> serviceType == resp.getServiceType())
                .findFirst()
                .map(resp -> new CityCountryInfo(
                        resp.getCity().getCode(),
                        resp.getCountry().getCode()
                ));
    }

    @Override
    public TripStatusResponseDTO ongoingTripStatus(TripStatusRequestDTO tripStatusRequestDTO) {
         TripStatusResponseDTO tripStatusResponseDTO = new TripStatusResponseDTO();

         if(tripStatusRequestDTO.getUserType().equalsIgnoreCase("USER")) {
             TripTracker tracker = tripTrackerRepository.findRunningTripByUserId(tripStatusRequestDTO.getUserId());

             tripStatusResponseDTO.setHasOngoingTrip(tracker != null);
         }

         else if(tripStatusRequestDTO.getUserType().equalsIgnoreCase("DRIVER")) {

             List<TripTracker> trackers = tripTrackerRepository.findRunningTripByDriverId(tripStatusRequestDTO.getUserId());
             TripTracker tracker = trackers.stream()
                     .filter((Objects::nonNull))
                     .filter(trip -> trip.getPairedAt() != null)
                     .min(Comparator.comparing(TripTracker::getPairedAt))
                     .orElse(null);

             tripStatusResponseDTO.setHasOngoingTrip(tracker != null);
         }

         return tripStatusResponseDTO;

    }


}
