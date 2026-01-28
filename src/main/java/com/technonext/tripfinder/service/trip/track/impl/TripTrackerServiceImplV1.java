//package com.technonext.tripfinder.service.trip.track.impl;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.technonext.tripfinder.cache.service.TripParticipantStatusCache;
//import com.technonext.tripfinder.config.ExternalServiceProperties;
//import com.technonext.tripfinder.enam.*;
//import com.technonext.tripfinder.exception.BadRequestException;
//import com.technonext.tripfinder.exception.BusinessValidationException;
//import com.technonext.tripfinder.exception.TripProcessingException;
//import com.technonext.tripfinder.mapper.DriverStatusEndResponseConverter;
//import com.technonext.tripfinder.mapper.EtaWithPolylineRequestConverter;
//import com.technonext.tripfinder.mapper.FinalFareResponseConverter;
//import com.technonext.tripfinder.mapper.TripEndKafkaMessageConverter;
//import com.technonext.tripfinder.model.dto.*;
//import com.technonext.tripfinder.model.dto.request.*;
//import com.technonext.tripfinder.model.dto.response.*;
//import com.technonext.tripfinder.model.entity.TripCancellationFee;
//import com.technonext.tripfinder.model.entity.TripTracker;
//import com.technonext.tripfinder.model.entity.TripTrackerLocation;
//import com.technonext.tripfinder.publishers.TripEndPublisher;
//import com.technonext.tripfinder.publishers.TripEventsPublisher;
//import com.technonext.tripfinder.repository.TripCancellationFeeRepository;
//import com.technonext.tripfinder.repository.TripTrackerRepository;
//import com.technonext.tripfinder.service.integration.*;
//import com.technonext.tripfinder.service.integration.impl.PushNotificationServiceImpl;
//import com.technonext.tripfinder.service.trip.track.TripTrackerLocationService;
//import com.technonext.tripfinder.service.trip.track.TripTrackerService;
//import com.technonext.tripfinder.utils.CsvRoadNetworkLoader;
//import com.technonext.tripfinder.utils.DateTimeUtils;
//import jakarta.transaction.Transactional;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.BeanUtils;
//import org.springframework.stereotype.Service;
//
//import java.math.BigDecimal;
//import java.time.Duration;
//import java.time.Instant;
//import java.util.*;
//import java.util.stream.Collectors;
//
//import static com.technonext.tripfinder.constants.Constant.WALLET_SERVICE;
//import static com.technonext.tripfinder.constants.status_dictionary.TripTrackerStatusDictionary.*;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class TripTrackerServiceImplV1 implements TripTrackerService {
//
//    private final TripParticipantStatusCache tripParticipantStatusCache;
//    private final TripTrackerRepository tripTrackerRepository;
//    private final TripEventsPublisher tripEventsPublisher;
//    private final FareService fareService;
//    private final TripEndPublisher tripEndPublisher;
//    private final EtaService etaService;
//    private final TripCancellationFeeRepository tripCancellationFeeRepository;
//    private final TripTrackerLocationService tripTrackerLocationService;
//    private final WalletService walletService;
//
//    private final String CLASS_NAME = this.getClass().getSimpleName();
//    private final LocationService locationService;
//    private final ObjectMapper objectMapper;
//    private final TripTrackerCurrentStatusServiceImpl tripTrackerCurrentStatusService;
//    private final TripDistanceService tripDistanceService;
//    private final CsvRoadNetworkLoader csvRoadNetworkLoader;
//    private final PushNotificationServiceImpl pushNotificationService;
//    private final ExternalServiceProperties externalServiceProperties;
//    private final ChatService chatService;
//
//
//    @Override
//    public void tripStatusGoToPickup(DriverStatusRequest request) {
//
//    }
//
//    @Override
//    public void tripStatusArrived(DriverStatusRequest request) {
//        final String method = "tripStatusArrived";
//        log.info("Start Driver {} has arrived for trip request {} at location ({}, {}) at time {}",
//                request.getDriverId(), request.getTripId(),
//                request.getLatitude(), request.getLongitude(),
//                request.getDriverTripStatus());
//        try {
//            if (request.getDriverTripStatus().equals(DriverTripStatus.ARRIVED)) {
//                if (request.getDriverId() != null) {
//                    //String userId = tripParticipantStatusCache.getPairedUserByDriverId(request.getDriverId());
//                    String userId = null;
//                    TripTracker tripTracker = tripTrackerRepository.findByTripId(request.getTripId());
//                    if (tripTracker != null && tripTracker.getUserId() != null) {
//                        userId = tripTracker.getUserId();
//                    }
//                    if (userId != null) {
//                        TripEventsKafkaMessageDTO dto = notifyToWebSocket(request, tripTracker, TripStatus.ARRIVED, null);
//                        tripTracker.setStatus(TripStatus.ARRIVED);
//                        tripTracker.setArrivedAt( DateTimeUtils.createInstantNow());
//                        tripTracker.setSocketMetadata(dto);
//                        tripTrackerRepository.save(tripTracker);
//
//                        NotificationEvent notificationEvent = pushNotificationService.buildPushNotificationEvent(
//                                Channel.PUSH,
//                                tripTracker.getUserId(),
//                                PushNotificationTemplate.DRIVER_REACHED.getTitle(),
//                                PushNotificationTemplate.DRIVER_REACHED.getBody(),
//                                null,
//                                ReceiverType.USER,
//                                ActionType.TRIP_DRIVER_REACHED
//                        );
//
//                        tripEventsPublisher.publish(request.getTripId(), dto);
//                        pushNotificationService.publishPushNotification(notificationEvent);
//
//
//                    } else {
//                        log.warn("No paired user found for driver {}", request.getDriverId());
//                    }
//                }
//            }
//            log.info("End Driver {} has arrived for trip trip {}", request.getDriverId(), request.getTripId());
//        } catch (Exception e) {
//            log.error("{}::{} - trip Status Arrived failed, tripId={}", CLASS_NAME, method, request.getTripId(), e);
//            throw new TripProcessingException(
//                    TRIP_STATUS_ARRIVED_ERROR.getStatusCode(),
//                    TRIP_STATUS_ARRIVED_ERROR.getMessage()
//            );
//        }
//    }
//
//    public TripEventsKafkaMessageDTO notifyToWebSocket(DriverStatusRequest request, TripTracker tripTracker, TripStatus status, FinalFareResponseDTO finalFareResponse) {
//        log.info("Notifying passenger that driver {} has " + status.name() + " for trip {}", request.getDriverId(), request.getTripId());
//        List<TripEventsKafkaMessageDTO.RouteNameDTO> routeNameDTOS = mapLocationsToRouteNames(tripTracker.getLocations());
//
//        List<TripTrackerLocationDTO> locations = new ArrayList<>();
//        tripTracker.getLocations()
//                .stream()
//                .filter(TripTrackerLocation::getActive)
//                .filter(l -> l.getLocationType() != LocationType.NEW_CURRENT_LOCATION)
//                .forEach( l -> {
//            TripTrackerLocationDTO loc = new TripTrackerLocationDTO();
//            BeanUtils.copyProperties(l, loc);
//            locations.add(loc);
//        });
//
//        //Keep it same as before to avoid extra call
//        UserDetailsResponse userInfo = tripTracker.getSocketMetadata().getUserInfo();
//        TripEventsKafkaMessageDTO.DriverInfo driverInfo = tripTracker.getSocketMetadata().getDriverInfo();
//
//        TripEventsKafkaMessageDTO tripEvent = TripEventsKafkaMessageDTO.builder()
//                .tripId(request.getTripId())
//                .tripRequestId(tripTracker.getTripRequestId())
//                .tripSearchId(tripTracker.getTripSearchId())
//                .userId(tripTracker.getUserId())
//                .driverId(tripTracker.getPairedDriverId())
//                .tripStatus(status)
//                .finalAgreedFare(tripTracker.getFare().getFinalAgreedFare())
//                .preWaitingTime(5) //TODO: need to calculate pre waiting time
//                .routesName(routeNameDTOS)
//                .assignedVehicle(VehicleDTO.builder()
//                        .serviceType(tripTracker.getService().getServiceType())
//                        .serviceOption(tripTracker.getService().getServiceOption())
//                        .name(tripTracker.getVehicleName())
//                        .brand(tripTracker.getVehicleBrand())
//                        .model(tripTracker.getVehicleModel())
//                        .color(tripTracker.getVehicleColor())
//                        .year(tripTracker.getVehicleYear())
//                        .numberPlate(tripTracker.getNumberPlate())
//                        .build())
//                .locations(locations)
//                .userInfo(userInfo)
//                .driverInfo(driverInfo)
//                .build();
//        if (finalFareResponse != null) {
//            tripEvent.setCollectionAmount(finalFareResponse.getCollectionAmount());
//            tripEvent.setUserFare(finalFareResponse.getUser());
//        }
//
//        return tripEvent;
//    }
//
//    @Override
//    public void tripStatusStart(DriverStatusRequest request) {
//
//        final String method = "tripStatusStart";
//        log.info("Start Driver {} has started trip request {} at location ({}, {}) at time {}",
//                request.getDriverId(), request.getTripId(),
//                request.getLatitude(), request.getLongitude(),
//                request.getDriverTripStatus());
//
//        try {
//            if (request.getDriverTripStatus().equals(DriverTripStatus.START)) {
//                if (request.getDriverId() != null) {
//                    //String userId = tripParticipantStatusCache.getPairedUserByDriverId(request.getDriverId());
//                    String userId = null;
//                    TripTracker tripTracker = tripTrackerRepository.findByTripId(request.getTripId());
//                    TripTrackerLocation pickupLocationForUpdate = tripTracker.getLocations().stream()
//                            .filter(loc -> loc.getLocationType() == LocationType.PICKUP && loc.getActive())
//                            .findFirst()
//                            .orElse(null);
//                    if (tripTracker.getUserId() != null) {
//                        userId = tripTracker.getUserId();
//                    }
//                    if (userId != null) {
//
//                        PolylineRequestDTO polylineRequestForDrop = new PolylineRequestDTO();
//
//                        //Set origin as current driver location
//                        PolylineRequestDTO.Location originForDrop = new PolylineRequestDTO.Location();
//                        originForDrop.setLatitude(request.getLatitude());
//                        originForDrop.setLongitude(request.getLongitude());
//                        polylineRequestForDrop.setOrigin(originForDrop);
//
//                        List<PolylineRequestDTO.Waypoint> waypoints = new ArrayList<>();
//                        tripTracker.getLocations()
//                                .stream()
//                                .filter(TripTrackerLocation::getActive)
//                                .forEach(l -> {
//                                    if (l.getLocationType().name().equalsIgnoreCase(LocationType.DROP.name())) {
//                                        PolylineRequestDTO.Location location = new PolylineRequestDTO.Location();
//                                        location.setLatitude(l.getLatitude());
//                                        location.setLongitude(l.getLongitude());
//                                        polylineRequestForDrop.setDestination(location);
//                                    }
//                                    if (l.getLocationType().name().equalsIgnoreCase(LocationType.STOPPAGE.name())) {
//                                        PolylineRequestDTO.Waypoint waypoint = new PolylineRequestDTO.Waypoint();
//                                        PolylineRequestDTO.Location stoppageLocation = new PolylineRequestDTO.Location();
//                                        stoppageLocation.setLatitude(l.getLatitude());
//                                        stoppageLocation.setLongitude(l.getLongitude());
//                                        waypoint.setStoppage(stoppageLocation);
//                                        waypoint.setWaypointOrder(l.getStoppageOrder());
//                                        waypoints.add(waypoint);
//                                    }
//                                });
//                        polylineRequestForDrop.setWaypoints(waypoints);
//
//                        ServiceCriteriaDTO service = new ServiceCriteriaDTO();
//                        BeanUtils.copyProperties(tripTracker.getService(), service);
//                        EtaWithPolylineRequestDTO etaWithPolylineRequestForDrop = EtaWithPolylineRequestConverter.toDto(polylineRequestForDrop, service);
//
//                        EtaWithPolylineResponseDTO pickupEtaAndPolylineForDrop = etaService.calculateEtaWithPolyline(etaWithPolylineRequestForDrop);
//
//                        EtaWithPolylineResponseDTO.Route route = new EtaWithPolylineResponseDTO.Route();
//                        Integer nextStoppage = null;
//                        if (!waypoints.isEmpty()) {
//                            nextStoppage = 1;
//                        }
//                        route = getSegmentFromPolyline(pickupEtaAndPolylineForDrop.getRoutes(), nextStoppage);
//
//                        TripEventsKafkaMessageDTO.ETA eta = TripEventsKafkaMessageDTO.ETA.builder()
//                                .timeUnit(pickupEtaAndPolylineForDrop.getTimeUnit())
//                                .distanceUnit(pickupEtaAndPolylineForDrop.getDistanceUnit())
//                                .dropOffEta(route.getDuration())
//                                .dropOffDistance(route.getDistance())
//                                .build();
//                        //TODO: update pickup to dropOff eta in DB
//                        TripEventsKafkaMessageDTO dto = notifyToWebSocketTripStart(request, tripTracker, TripStatus.START, pickupEtaAndPolylineForDrop, eta, nextStoppage);
//                        tripTracker.setStatus(TripStatus.START);
//                        tripTracker.setStartedAt( DateTimeUtils.createInstantNow());
//                        tripTracker.setSocketMetadata(dto);
//                        tripTrackerLocationService.completeLocation(request,pickupLocationForUpdate);
//                        tripTrackerRepository.save(tripTracker);
//
//
//                        NotificationEvent notificationEvent = pushNotificationService.buildPushNotificationEvent(
//                                Channel.PUSH,
//                                tripTracker.getUserId(),
//                                PushNotificationTemplate.TRIP_STARTED.getTitle(),
//                                PushNotificationTemplate.TRIP_STARTED.getBody(),
//                                null,
//                                ReceiverType.USER,
//                                ActionType.TRIP_STARTED
//                        );
//
//                        tripEventsPublisher.publish(request.getTripId(), dto);
//                        pushNotificationService.publishPushNotification(notificationEvent);
//
//
//                    } else {
//                        log.warn("No paired user found for driver {}", request.getDriverId());
//                    }
//                }
//            }
//            log.info("End Driver {} has started for trip trip {}", request.getDriverId(), request.getTripId());
//        } catch (Exception e) {
//            log.error("{}::{} - trip Status Start failed, tripId={}", CLASS_NAME, method, request.getTripId(), e);
//            throw new TripProcessingException(
//                    TRIP_STATUS_START_ERROR.getStatusCode(),
//                    TRIP_STATUS_START_ERROR.getMessage()
//            );
//        }
//    }
//
//    private EtaWithPolylineResponseDTO.Route getSegmentFromPolyline(List<EtaWithPolylineResponseDTO.Route> routes, Integer stoppageOrder) {
//        if (routes == null || routes.isEmpty()) {
//            return null;
//        }
//        return routes.stream()
//                .filter(s -> Objects.equals(s.getWaypointOrder(), stoppageOrder))
//                .findFirst()
//                .orElse(null);
//    }
//
//    @Override
//    public void tripStatusStoppages(DriverStatusRequest request) {
//
//        final String method = "tripStatusArrived";
//        log.info("At Stoppage {} Driver {} has arrived for trip request {} at location ({}, {}) at time {}",
//                request.getStoppageOrder(),
//                request.getDriverId(), request.getTripId(),
//                request.getLatitude(), request.getLongitude(),
//                request.getDriverTripStatus());
//
//        try {
//            if (request.getDriverTripStatus().equals(DriverTripStatus.STOPPAGE)) {
//                if (request.getDriverId() != null) {
//                    // String userId = tripParticipantStatusCache.getPairedUserByDriverId(request.getDriverId());
//                    String userId = null;
//                    TripTracker tripTracker = tripTrackerRepository.findByTripId(request.getTripId());
//                    TripTrackerLocation stoppageLocationUpdate = tripTracker.getLocations().stream()
//                            .filter(loc -> loc.getLocationType() == LocationType.STOPPAGE && loc.getStoppageOrder().equals(request.getStoppageOrder()) && loc.getActive())
//                            .findFirst()
//                            .orElse(null);
//                    if (tripTracker.getUserId() != null) {
//                        userId = tripTracker.getUserId();
//                    }
//                    if (userId != null) {
//
//                        PolylineRequestDTO polylineRequestForDrop = new PolylineRequestDTO();
//
//                        //Set origin as current driver location
//                        PolylineRequestDTO.Location originForDrop = new PolylineRequestDTO.Location();
//                        originForDrop.setLatitude(request.getLatitude());
//                        originForDrop.setLongitude(request.getLongitude());
//                        polylineRequestForDrop.setOrigin(originForDrop);
//
//                        List<PolylineRequestDTO.Waypoint> waypoints = new ArrayList<>();
//                        tripTracker.getLocations()
//                                .stream()
//                                .filter(TripTrackerLocation::getActive)
//                                .forEach(l -> {
//                                    if (l.getLocationType().name().equalsIgnoreCase(LocationType.DROP.name())) {
//                                        PolylineRequestDTO.Location location = new PolylineRequestDTO.Location();
//                                        location.setLatitude(l.getLatitude());
//                                        location.setLongitude(l.getLongitude());
//                                        polylineRequestForDrop.setDestination(location);
//                                    }
//                                    if (l.getLocationType().name().equalsIgnoreCase(LocationType.STOPPAGE.name()) && !(l.getStoppageOrder() <= request.getStoppageOrder())) {
//                                        PolylineRequestDTO.Waypoint waypoint = new PolylineRequestDTO.Waypoint();
//                                        PolylineRequestDTO.Location stoppageLocation = new PolylineRequestDTO.Location();
//                                        stoppageLocation.setLatitude(l.getLatitude());
//                                        stoppageLocation.setLongitude(l.getLongitude());
//                                        waypoint.setStoppage(stoppageLocation);
//                                        waypoint.setWaypointOrder(l.getStoppageOrder());
//                                        waypoints.add(waypoint);
//                                    }
//                                });
//                        polylineRequestForDrop.setWaypoints(waypoints);
//
//                        ServiceCriteriaDTO service = new ServiceCriteriaDTO();
//                        BeanUtils.copyProperties(tripTracker.getService(), service);
//
//                        EtaWithPolylineRequestDTO etaWithPolylineRequestForDrop = EtaWithPolylineRequestConverter.toDto(polylineRequestForDrop, service);
//                        EtaWithPolylineResponseDTO pickupEtaAndPolylineForDrop = etaService.calculateEtaWithPolyline(etaWithPolylineRequestForDrop);
//
//                        EtaWithPolylineResponseDTO.Route route = new EtaWithPolylineResponseDTO.Route();
//
//                        Integer maxStoppage = getMaxStoppageOrder(tripTracker);
//
//                        Integer nextStoppage = (request.getStoppageOrder() < maxStoppage ? request.getStoppageOrder() + 1 : null);
//
//                        route = getSegmentFromPolyline(pickupEtaAndPolylineForDrop.getRoutes(), nextStoppage);
//
//                        TripEventsKafkaMessageDTO.ETA eta = TripEventsKafkaMessageDTO.ETA.builder()
//                                .timeUnit(pickupEtaAndPolylineForDrop.getTimeUnit())
//                                .distanceUnit(pickupEtaAndPolylineForDrop.getDistanceUnit())
//                                .dropOffEta(route.getDuration())
//                                .dropOffDistance(route.getDistance())
//                                .build();
//
//                        //TODO: update pickup to dropOff eta in DB
//                        TripEventsKafkaMessageDTO dto = notifyToWebSocketTripStoppage(request, tripTracker, TripStatus.STOPPAGE, pickupEtaAndPolylineForDrop, eta, nextStoppage);
//                        tripTracker.setStatus(TripStatus.STOPPAGE);
//                        tripTracker.setStoppageOrder(request.getStoppageOrder());
//                        tripTracker.setSocketMetadata(dto);
//                        tripTrackerLocationService.completeLocation(request,stoppageLocationUpdate);
//                        tripTrackerRepository.save(tripTracker);
//                        tripEventsPublisher.publish(request.getTripId(), dto);
//
//                        TripEtaState tripEtaState = tripTrackerCurrentStatusService.buildInitialState(tripTracker, pickupEtaAndPolylineForDrop,
//                                request.getLatitude(), request.getLongitude());
//                        tripParticipantStatusCache.addTripStateByTripId(tripEtaState.getTripId(), tripEtaState);
//                    } else {
//                        log.warn("No paired user found for driver {}", request.getDriverId());
//                    }
//                }
//            }
//            log.info("End At Stoppage {} Driver {} has arrived for trip trip {}", request.getStoppageOrder(), request.getDriverId(), request.getTripId());
//        } catch (Exception e) {
//            log.error("{}::{} - trip Status Stoppage {} failed, tripId={}", CLASS_NAME, method, request.getStoppageOrder(), request.getTripId(), e);
//            throw new TripProcessingException(
//                    TRIP_STATUS_STOPPAGE_ERROR.getStatusCode(),
//                    TRIP_STATUS_STOPPAGE_ERROR.getMessage()
//            );
//        }
//    }
//
//    private Integer getMaxStoppageOrder(TripTracker tripTracker) {
//
//        return tripTracker.getLocations().stream()
//                .filter(TripTrackerLocation::getActive)
//                .filter(l -> l.getLocationType() == LocationType.STOPPAGE)
//                .map(TripTrackerLocation::getStoppageOrder)
//                .filter(Objects::nonNull)
//                .max(Integer::compareTo)
//                .orElse(null);
//    }
//
//    public TripEventsKafkaMessageDTO notifyToWebSocketTripStoppage(DriverStatusRequest request, TripTracker tripTracker, TripStatus status, EtaWithPolylineResponseDTO etaWithPolyline, TripEventsKafkaMessageDTO.ETA eta, Integer nextStop) {
//        log.info("Notifying passenger that driver {} has arrived at stoppage {} for trip {}", request.getDriverId(), request.getStoppageOrder(), request.getTripId());
//        List<TripEventsKafkaMessageDTO.RouteNameDTO> routeNameDTOS = mapLocationsToRouteNames(tripTracker.getLocations());
//
//        List<TripTrackerLocationDTO> locations = new ArrayList<>();
//        tripTracker.getLocations()
//                .stream()
//                .filter(TripTrackerLocation::getActive)
//                .filter(l -> l.getLocationType() != LocationType.NEW_CURRENT_LOCATION)
//                .forEach( l -> {
//                    TripTrackerLocationDTO loc = new TripTrackerLocationDTO();
//                    BeanUtils.copyProperties(l, loc);
//                    locations.add(loc);
//                });
//        UserDetailsResponse userInfo = tripTracker.getSocketMetadata().getUserInfo();
//        TripEventsKafkaMessageDTO.DriverInfo driverInfo = tripTracker.getSocketMetadata().getDriverInfo();
//
//        return TripEventsKafkaMessageDTO.builder()
//                .tripId(request.getTripId())
//                .tripRequestId(tripTracker.getTripRequestId())
//                .tripSearchId(tripTracker.getTripSearchId())
//                .userId(tripTracker.getUserId())
//                .driverId(tripTracker.getPairedDriverId())
//                .tripStatus(status)
//                .finalAgreedFare(tripTracker.getFare().getFinalAgreedFare())
//                .stoppageOrder(request.getStoppageOrder())
//                .nextStop(nextStop)
//                .routesName(routeNameDTOS)
//                .assignedVehicle(VehicleDTO.builder()
//                        .serviceType(tripTracker.getService().getServiceType())
//                        .serviceOption(tripTracker.getService().getServiceOption())
//                        .name(tripTracker.getVehicleName())
//                        .brand(tripTracker.getVehicleBrand())
//                        .model(tripTracker.getVehicleModel())
//                        .color(tripTracker.getVehicleColor())
//                        .year(tripTracker.getVehicleYear())
//                        .numberPlate(tripTracker.getNumberPlate())
//                        .build())
//                .eta(eta)
//                .etaWithPolyline(etaWithPolyline)
//                .locations(locations)
//                .userInfo(userInfo)
//                .newFare(tripTracker.getSocketMetadata().getNewFare())
//                .driverInfo(driverInfo)
//                .build();
//    }
//
//    public TripEventsKafkaMessageDTO notifyToWebSocketTripStart(DriverStatusRequest request, TripTracker tripTracker, TripStatus status, EtaWithPolylineResponseDTO etaWithPolyline, TripEventsKafkaMessageDTO.ETA eta, Integer nextStop) {
//        log.info("Notifying passenger that driver {} has arrived for trip {}", request.getDriverId(), request.getTripId());
//
//        List<TripEventsKafkaMessageDTO.RouteNameDTO> routeNameDTOS = mapLocationsToRouteNames(tripTracker.getLocations());
//
//        List<TripTrackerLocationDTO> locations = new ArrayList<>();
//        tripTracker.getLocations()
//                .stream()
//                .filter(TripTrackerLocation::getActive)
//                .filter(l -> l.getLocationType() != LocationType.NEW_CURRENT_LOCATION)
//                .forEach( l -> {
//                    TripTrackerLocationDTO loc = new TripTrackerLocationDTO();
//                    BeanUtils.copyProperties(l, loc);
//                    locations.add(loc);
//                });
//        UserDetailsResponse userInfo = tripTracker.getSocketMetadata().getUserInfo();
//        TripEventsKafkaMessageDTO.DriverInfo driverInfo = tripTracker.getSocketMetadata().getDriverInfo();
//
//        return TripEventsKafkaMessageDTO.builder()
//                .tripId(request.getTripId())
//                .tripRequestId(tripTracker.getTripRequestId())
//                .tripSearchId(tripTracker.getTripSearchId())
//                .userId(tripTracker.getUserId())
//                .driverId(tripTracker.getPairedDriverId())
//                .tripStatus(status)
//                .finalAgreedFare(tripTracker.getFare().getFinalAgreedFare())
//                .stoppageOrder(request.getStoppageOrder())
//                .nextStop(nextStop)
//                .routesName(routeNameDTOS)
//                .assignedVehicle(VehicleDTO.builder()
//                        .serviceType(tripTracker.getService().getServiceType())
//                        .serviceOption(tripTracker.getService().getServiceOption())
//                        .name(tripTracker.getVehicleName())
//                        .brand(tripTracker.getVehicleBrand())
//                        .model(tripTracker.getVehicleModel())
//                        .color(tripTracker.getVehicleColor())
//                        .year(tripTracker.getVehicleYear())
//                        .numberPlate(tripTracker.getNumberPlate())
//                        .build())
//                .eta(eta)
//                .etaWithPolyline(etaWithPolyline)
//                .locations(locations)
//                .userInfo(userInfo)
//                .driverInfo(driverInfo)
//                .build();
//    }
//
//    private List<TripEventsKafkaMessageDTO.RouteNameDTO> mapLocationsToRouteNames(List<TripTrackerLocation> locations) {
//
//        if (locations == null) return Collections.emptyList();
//
//        return locations.stream()
//                .filter(l -> !l.getLocationType().equals(LocationType.NEW_CURRENT_LOCATION)
//                        && l.getActive())
//                .map(loc -> {
//                    TripEventsKafkaMessageDTO.RouteNameDTO dto = new TripEventsKafkaMessageDTO.RouteNameDTO();
//                    dto.setGeocodeName(loc.getGeocodeName());
//                    dto.setLocationType(
//                            loc.getLocationType() != null ? loc.getLocationType().name() : null
//                    );
//                    dto.setStoppageOrder(loc.getStoppageOrder());
//                    return dto;
//                })
//                .toList();
//    }
//
//
//    @Override
//    public DriverStatusEndResponseDTO tripStatusEnd(DriverStatusEndRequest request, String token) {
//
//        final String method = "tripStatusEnd";
//        log.info("Driver {} has end for trip request {} at location ({}, {}) at time {}",
//                request.getDriverId(), request.getTripId(),
//                request.getLatitude(), request.getLongitude(),
//                request.getDriverTripStatus());
//
//        try {
//            DriverStatusEndResponseDTO driverStatusEndResponse = new DriverStatusEndResponseDTO();
//            TripEventsKafkaMessageDTO dto = new TripEventsKafkaMessageDTO();
//            ZoneInfoDTO zoneInfo = new ZoneInfoDTO();
//            if (request.getDriverTripStatus().equals(DriverTripStatus.END)) {
//                if (request.getDriverId() != null) {
//                    //String userId = tripParticipantStatusCache.getPairedUserByDriverId(request.getDriverId());
//                    String userId = null;
//                    TripTracker tripTracker = tripTrackerRepository.findByTripId(request.getTripId());
//                    TripTrackerLocation dropLocationUpdate = tripTracker.getLocations().stream()
//                            .filter(loc -> loc.getLocationType() == LocationType.DROP && loc.getActive())
//                            .findFirst()
//                            .orElse(null);
//                    if (tripTracker.getUserId() != null) {
//                        userId = tripTracker.getUserId();
//                    }
//                    if (userId != null) {
//                        Instant endedAt =  DateTimeUtils.createInstantNow();
//                        Integer finalDropOffEta = Math.toIntExact(Duration.between(tripTracker.getStartedAt(), endedAt).toMinutes());
//                        double finalDropOffDistance = getCompletedDistanceByDriverForTripEnd(tripTracker, token, request);
//                        tripTracker.setStatus(TripStatus.END);
//                        tripTracker.setEndedAt(endedAt);
//                        // Resolve zone info
//                        populateZoneInfo(tripTracker, zoneInfo, token);
//                        FinalFareRequestDTO finalFareRequestDTO = FinalFareResponseConverter.toDTO(tripTracker,
//                                userId,
//                                request,
//                                tripCancellationFeeRepository,
//                                zoneInfo,
//                                finalDropOffEta,
//                                finalDropOffDistance
//                        );
//                        FinalFareResponseDTO finalFareResponse = fareService.calculateFinalFare(finalFareRequestDTO, token);
//                        driverStatusEndResponse = DriverStatusEndResponseConverter.toDTO(tripTracker, request,
//                                finalFareResponse,
//                                finalDropOffEta,
//                                finalDropOffDistance
//                        );
//                        DriverStatusRequest driverStatusRequest = new DriverStatusRequest();
//                        BeanUtils.copyProperties(request, driverStatusRequest);
//                        TripTracker.ETA eta = tripTracker.getEta();
//                        if (eta == null) {
//                            eta = new TripTracker.ETA();
//                        }
//                        eta.setFinalDropOffEta(finalDropOffEta);
//                        eta.setFinalDropOffDistance(finalDropOffDistance);
//                        tripTracker.setEta(eta);
//                        TripTracker.Fare fare = tripTracker.getFare();
//                        if (fare == null) {
//                            fare = new TripTracker.Fare();
//                        }
//                        fare.setFinalFare(finalFareResponse.getCollectionAmount());
//                        tripTracker.setFare(fare);
//                        tripTracker.setFinalFareBreakdown(finalFareResponse);
//                        DriverStatusRequest driverStatusRequestForCompleteLocation = DriverStatusRequest.builder()
//                                .tripId(request.getTripId())
//                                .driverId(request.getDriverId())
//                                .latitude(request.getLatitude())
//                                .longitude(request.getLongitude())
//                                .driverTripStatus(request.getDriverTripStatus())
//                                .build();
//                        tripTrackerLocationService.completeLocation(driverStatusRequestForCompleteLocation,dropLocationUpdate);
//                        notifyToKafkaEvent(tripTracker); //TODO: need to update trip end event to Kafka
//                        dto = notifyToWebSocket(driverStatusRequest, tripTracker, TripStatus.END, finalFareResponse);
//                        tripTracker.setSocketMetadata(dto);
//                        tripTracker.setTripEndResponse(driverStatusEndResponse);
//                        tripTrackerRepository.save(tripTracker);
//                        if (Objects.nonNull(finalFareResponse)) {
//                            updateCancellationFeeStatus(userId);
//                        }
//                        // Clear Cache
//                        tripParticipantStatusCache.removePairedUserByDriverId(request.getDriverId());
//                        tripParticipantStatusCache.removeTripRequestIdByPairedUser(userId);
//                        tripParticipantStatusCache.clearAll(tripTracker.getTripRequestId());
//                        tripParticipantStatusCache.clearForwardDispatchCache(tripTracker.getPairedDriverId());
//
//                        closeChatSession(request, token);
//
//                        NotificationEvent notificationEvent = pushNotificationService.buildPushNotificationEvent(
//                                Channel.PUSH,
//                                tripTracker.getUserId(),
//                                PushNotificationTemplate.TRIP_FINISHED.getTitle(),
//                                PushNotificationTemplate.TRIP_FINISHED.getBody(),
//                                null,
//                                ReceiverType.USER,
//                                ActionType.TRIP_FINISHED
//                        );
//
//                        tripEventsPublisher.publish(request.getTripId(), dto);
//                        pushNotificationService.publishPushNotification(notificationEvent);
//
//                    }
//                }
//            }
//            log.info("End Driver {} has end for trip trip {}", request.getDriverId(), request.getTripId());
//            return driverStatusEndResponse;
//        } catch (Exception e) {
//            log.error("{}::{} - trip Status End failed, tripId={}", CLASS_NAME, method, request.getTripId(), e);
//            throw new TripProcessingException(
//                    TRIP_STATUS_END_ERROR.getStatusCode(),
//                    TRIP_STATUS_END_ERROR.getMessage()
//            );
//        }
//    }
//
//    @Override
//    @Transactional
//    public void tripStatusCashCollected(DriverStatusRequest request, String token) {
//
//        final String method = "tripStatusCashCollected";
//        log.info("Start Driver {} has collected cash for trip request {} at location ({}, {}) at time {}",
//                request.getDriverId(), request.getTripId(),
//                request.getLatitude(), request.getLongitude(),
//                request.getDriverTripStatus());
//
//        try {
//            if (request.getDriverTripStatus().equals(DriverTripStatus.CASH_COLLECTED)) {
//                if (request.getDriverId() != null) {
//                    TripTracker tripTracker = tripTrackerRepository.findByTripId(request.getTripId());
//                    if (tripTracker != null && tripTracker.getUserId() != null) {
//
//                        TripEventsKafkaMessageDTO dto = new TripEventsKafkaMessageDTO();
//                        dto = notifyToWebSocket(request, tripTracker, TripStatus.CASH_COLLECTED, null);
//                        log.info("Notifying passenger that driver {} has collected cash for trip {}", request.getDriverId(), request.getTripId());
//
//                        //This task done from fare service so that no need to implement from here(trip service)
////                        TransactionResponse transactionResponse =
////                                createWalletTransaction(tripTracker, token);
////                        if(transactionResponse != null && transactionResponse.getStatus() != null){
////                            tripTracker.setTransactionStatus(transactionResponse.getStatus());
////                        }
//                        tripTracker.setSocketMetadata(dto);
//                        tripTracker.setStatus(TripStatus.CASH_COLLECTED);
//                        tripTracker.setRatingByDriverToUser(RatingStatus.PENDING);
//                        tripTracker.setRatingByUserToDriver(RatingStatus.PENDING);
//                        tripTrackerRepository.save(tripTracker);
//                        tripCancellationFeeRepository.updateCancellationFeeStatus(tripTracker.getUserId(),
//                                CancellationFeeStatus.ADJUSTED, CancellationFeeStatus.IN_PROGRESS,  DateTimeUtils.createInstantNow());
//
//                        tripEventsPublisher.publish(request.getTripId(), dto);
//                    } else {
//                        log.warn("No paired user found for driver {}", request.getDriverId());
//                    }
//                }
//            }
//            log.info("End Driver {} has collected cash for trip {}", request.getDriverId(), request.getTripId());
//        } catch (Exception e) {
//            log.error("{}::{} - trip Status Cash Collected failed, tripId={}", CLASS_NAME, method, request.getTripId(), e);
//            throw new TripProcessingException(
//                    TRIP_STATUS_CASH_COLLECTION_ERROR.getStatusCode(),
//                    TRIP_STATUS_CASH_COLLECTION_ERROR.getMessage()
//            );
//        }
//    }
//
//    private void closeChatSession(DriverStatusEndRequest request, String token) {
//        try {
//            ChatSessionCloseRequest chatSessionCloseRequest = ChatSessionCloseRequest.builder().tripId(request.getTripId()).build();
//            chatService.chatSessionClose(chatSessionCloseRequest, token);
//        } catch (Exception e) {
//            log.warn("Failed to close chat session for trip {}: {}", request.getTripId(), e.getMessage());
//        }
//    }
//
//    private void updateCancellationFeeStatus(String userId) {
//        List<TripCancellationFee> pendingCancellationFeesByUser
//                = tripCancellationFeeRepository.findAllByUserIdAndStatus(userId, CancellationFeeStatus.PENDING);
//
//        if (!pendingCancellationFeesByUser.isEmpty()) {
//            pendingCancellationFeesByUser.forEach(fee ->
//                    fee.setCancellationFeeStatus(CancellationFeeStatus.IN_PROGRESS)
//            );
//            tripCancellationFeeRepository.saveAll(pendingCancellationFeesByUser);
//        }
//    }
//
//    void notifyToKafkaEvent(TripTracker tripTracker) {
//        TripTrackerDTO dto = TripEndKafkaMessageConverter.toDTO(tripTracker);
//        tripEndPublisher.publish(tripTracker.getTripId(), dto);
//    }
//
//    @Override
//    public List<TripTrackerDTO> tripStatus() {
//        List<TripTracker> tripTrackers = tripTrackerRepository.findRunningTrip();
//        return tripTrackers.stream().map(TripEndKafkaMessageConverter::toDTO).toList();
//    }
//
//    @Override
//    public TripTrackerDTO getTripTrack(String tripId) {
//        TripTracker tripTracker = tripTrackerRepository.findByTripId(tripId);
//        return TripEndKafkaMessageConverter.toDTO(tripTracker);
//    }
//
//    private TransactionResponse createWalletTransaction(TripTracker tripTracker, String token) {
//        try {
//            String secretKey = externalServiceProperties.getSecretKey(WALLET_SERVICE);
//            FinalFareResponseDTO finalFareResponse = tripTracker.getFinalFareBreakdown();
//
//            // Determine balance type, flow direction, and last transaction amount
//            BalanceFlow lastTransactionInfo = extractLastTransactionInfo(finalFareResponse);
//
//            TransactionRequest transactionRequest = TransactionRequest.builder()
//                    .tripId(tripTracker.getTripId())
//                    .balanceType(lastTransactionInfo.getBalanceType())
//                    .lastTransactionAmount(lastTransactionInfo.getAmount())
//                    .flowDirection(lastTransactionInfo.getFlowDirection())
//                    .paymentMethod(PaymentMethod.WALLET)
//                    .reason("TRIP_COMMISSION")
//                    .transactionType(TransactionType.TRIP_COMMISSION)
//                    .referenceType("TRIP")
//                    .referenceId(tripTracker.getTripId())
//                    .serviceSource(ServiceSource.TRIP)
//                    .build();
//
//            return walletService.crateTransections(
//                    List.of(transactionRequest),
//                    secretKey,
//                    token
//            );
//
//        } catch (Exception e) {
//            log.error("Wallet transaction failed for tripId={}", tripTracker.getTripId(), e);
//            return null;
//        }
//    }
//
//    // Extract last transaction info from fare
//    private BalanceFlow extractLastTransactionInfo(FinalFareResponseDTO finalFareResponse) {
//        if (finalFareResponse == null || finalFareResponse.getDriver() == null
//                || finalFareResponse.getDriver().getFinalCalculation() == null) {
//            return new BalanceFlow(null, null, null);
//        }
//
//        List<FinalFareResponseDTO.Item> items = finalFareResponse.getDriver().getFinalCalculation().getItems();
//
//        // Try "You Pay to PortYou"
//        Optional<BigDecimal> payToPortYou = items.stream()
//                .filter(i -> "You_Pay_to_PortYou".equalsIgnoreCase(i.getKey()))
//                .map(FinalFareResponseDTO.Item::getAmount)
//                .findFirst();
//
//        if (payToPortYou.isPresent()) {
//            return new BalanceFlow(BalanceType.DUE, FlowDirection.DRIVER_DUE_CASH_IN, payToPortYou.get());
//        }
//
//        // Try "PortYou Pay to You"
//        Optional<BigDecimal> portYouPayToYou = items.stream()
//                .filter(i -> "PortYou_Pay_to_You".equalsIgnoreCase(i.getKey()))
//                .map(FinalFareResponseDTO.Item::getAmount)
//                .findFirst();
//
//        return portYouPayToYou.map(bigDecimal -> new BalanceFlow(BalanceType.DIGITAL, FlowDirection.DRIVER_DIGITAL_CASH_IN, bigDecimal)).orElseGet(() -> new BalanceFlow(null, null, null));
//
//    }
//
//    @Override
//    public UpdateDestinationStoppageResponse updateDestinationStoppage(
//            UpdateDestinationStoppageRequest request,
//            String token
//    ) {
//
//        TripTracker tripTracker = getTripTracker(request.getTripId());
//
//        validateRequest(tripTracker);
//
//        TripTracker.ServiceDetailsSearch oldService = tripTracker.getService();
//
//        TripTypeRequestDTO tripTypeRequestDTO = buildTripTypeRequest(request);
//
//        List<TripTypeResponseDTO> tripType = locationService.getTripType(tripTypeRequestDTO, token);
//
//        TripTypeResponseDTO tripTypeResponseDTO = tripType.stream()
//                .filter(t -> t.getServiceType().equals(oldService.getServiceType()))
//                .findFirst()
//                .orElseThrow(() -> new BadRequestException("Trip type not found", "TRIP_TYPE_NOT_FOUND"));
//
//        ServiceCriteriaDTO updatedServiceDetails = updateServiceDetails(oldService, tripTypeResponseDTO);
//
//        EtaWithPolylineResponseDTO etaWithPolyline = calculateEtaPolyline(request, updatedServiceDetails);
//
//        ChangeDestinationFareRequest fareRequest =
//                buildFareRequest(tripTracker, updatedServiceDetails, etaWithPolyline, token);
//
//        ChangeDestinationFareResponse fareResponse =
//                fareService.calculateChangeDestinationFare(fareRequest, token);
//
//        NotificationEvent notificationEvent = pushNotificationService.buildPushNotificationEvent(
//                Channel.PUSH,
//                tripTracker.getPairedDriverId(),
//                PushNotificationTemplate.STOPPAGE_CHANGED.getTitle(),
//                PushNotificationTemplate.STOPPAGE_CHANGED.getBody(),
//                null,
//                ReceiverType.DRIVER,
//                ActionType.TRIP_USER_EDITED_DESTINATION
//        );
//
//        pushNotificationService.publishPushNotification(notificationEvent);
//
//        return buildUpdateResponse(request, updatedServiceDetails, etaWithPolyline, fareResponse);
//    }
//
//    private void validateRequest(TripTracker tripTracker) {
//        if (Objects.isNull(tripTracker)) {
//            throw new BadRequestException("Trip Id is required", "NEED_TO_ADD_ERROR_CODE");
//        }
//    }
//
//    private TripTracker getTripTracker(String tripId) {
//        return tripTrackerRepository.findByTripId(tripId);
//    }
//
//    private TripTypeRequestDTO buildTripTypeRequest(UpdateDestinationStoppageRequest request) {
//        return TripTypeRequestDTO.builder()
//                .sourceLocation(toLatLng(request.getCurrentLocation()))
//                .pickup(toLatLng(request.getCurrentLocation()))
//                .drop(toLatLng(request.getDrop()))
//                .destination(toLatLng(request.getDrop()))
//                .stoppages(toLatLngList(request.getStoppages()))
//                .build();
//    }
//
//    private ServiceCriteriaDTO updateServiceDetails(
//            TripTracker.ServiceDetailsSearch oldService,
//            TripTypeResponseDTO tripType
//    ) {
//        return ServiceCriteriaDTO.builder()
//                .serviceType(oldService.getServiceType())
//                .serviceOption(oldService.getServiceOption())
//                .tripType(tripType.getTripType())
//                .bookingType(oldService.getBookingType())
//                .scheduleType(oldService.getScheduleType())
//                .serviceCategory(oldService.getServiceCategory())
//                .build();
//    }
//
//    @Override
//    @Transactional
//    public void confirmDestinationStoppage(ConfirmDestinationStoppageRequest request, String token) {
//        final String method = "confirmDestinationStoppage";
//        log.info("[{}] start - tripId={}", method, request.getTripId());
//
//        validateRequest(request);
//
//        // 1️Load TripTracker
//        TripTracker tripTracker = tripTrackerRepository.findByTripId(request.getTripId());
//        if (tripTracker == null) {
//            log.error("[{}] TripTracker not found for tripId={}", method, request.getTripId());
//            throw new BusinessValidationException(
//                    TRIP_TRACKER_NOT_FOUND_ERROR.getStatusCode(),
//                    TRIP_TRACKER_NOT_FOUND_ERROR.getMessage()
//            );
//        }
//
//        // 2️Convert incoming locations → TripTrackerLocation entities
//        List<TripTrackerLocation> updatedLocations = buildUpdatedLocations(tripTracker, request);
//        List<TripTrackerLocation> locationsForAddressList = new ArrayList<>(tripTracker.getLocations().stream()
//                .filter(TripTrackerLocation::getCompleted)
//                .toList());
//        locationsForAddressList.addAll(updatedLocations);
//
//        // 3️Determine next stoppage order
//        Integer nextStoppage = computeNextStoppage(updatedLocations);
//        log.debug("[{}] nextStoppage={}", method, nextStoppage);
//
//        // 4️Replace active locations with new ones
//        tripTrackerLocationService.replaceActiveLocations(tripTracker, updatedLocations);
//        log.info("[{}] Active locations replaced for tripTrackerId={}", method, tripTracker.getId());
//
//        // 5️Build ETA object from polyline
//        TripEventsKafkaMessageDTO.ETA eta = buildEtaFromPolyline(request, nextStoppage);
//        TripEventsKafkaMessageDTO event = buildNotifyDestinationChange(
//                request,
//                tripTracker,
//                tripTracker.getStatus(),
//                request.getEtaWithPolyline(),
//                eta,
//                nextStoppage,
//                locationsForAddressList
//        );
//        // 6️Update TripTracker metadata BEFORE notify
//        //tripTracker.setFare();
//        TripTracker.ServiceDetailsSearch serviceDetails = tripTracker.getService();
//        serviceDetails.setTripType(request.getServiceDetails()!= null && request.getServiceDetails().getTripType() != null? request.getServiceDetails().getTripType() : serviceDetails.getTripType());
//        tripTracker.setService(serviceDetails);
//        tripTracker.setIsChangedLocation(true);
//        tripTracker.setSocketMetadata(event);  // or event summary if needed
//        tripTrackerRepository.save(tripTracker);
//
//        log.debug("[{}] TripTracker metadata updated tripTrackerId={}", method, tripTracker.getId());
//
//        // 7️Notify to websocket
//        tripEventsPublisher.publish(request.getTripId(), event);
//
//        // Send Push Notification to Driver
//        NotificationEvent notificationEvent = pushNotificationService.buildPushNotificationEvent(
//                Channel.PUSH,
//                tripTracker.getPairedDriverId(),
//                PushNotificationTemplate.STOPPAGE_CHANGED.getTitle(),
//                PushNotificationTemplate.STOPPAGE_CHANGED.getBody(),
//                null,
//                ReceiverType.DRIVER,
//                ActionType.TRIP_USER_EDITED_DESTINATION
//        );
//
//        pushNotificationService.publishPushNotification(notificationEvent);
//
//        log.info("[{}] completed - tripId={}", method, request.getTripId());
//    }
//
//    private void validateRequest(ConfirmDestinationStoppageRequest request) {
//        if (request.getTripId() == null || request.getTripId().isBlank()) {
//            log.error("TripId missing for confirm Destination/Stoppage");
//            throw new IllegalArgumentException("tripId is required");
//        }
//        if (request.getEtaWithPolyline() == null) {
//            log.warn("EtaWithPolyline missing for confirm Destination/Stoppage");
//        }
//    }
//
//    private List<TripTrackerLocation> buildUpdatedLocations(
//            TripTracker tracker,
//            ConfirmDestinationStoppageRequest request
//    ) {
//        List<TripTrackerLocation> list = new ArrayList<>();
//
//        if (request.getCurrentLocation() != null) {
//            list.add(mapLocationDtoToEntity(tracker, request.getCurrentLocation(), LocationType.NEW_CURRENT_LOCATION));
//        }
//
//        if (request.getDrop() != null) {
//            list.add(mapLocationDtoToEntity(tracker, request.getDrop(), LocationType.DROP));
//        }
//
//        if (request.getStoppages() != null) {
//            request.getStoppages().stream()
//                    .filter(Objects::nonNull)
//                    .map(s -> mapLocationDtoToEntity(tracker, s, LocationType.STOPPAGE))
//                    .forEach(list::add);
//        }
//
//        log.info("[{}] prepared {} updated locations", "confirmDestinationStoppage", list.size());
//        return list;
//    }
//
//    private Integer computeNextStoppage(List<TripTrackerLocation> locations) {
//        return locations.stream()
//                .filter(l -> l.getLocationType() == LocationType.STOPPAGE)
//                .filter(l -> !Boolean.TRUE.equals(l.getCompleted()))
//                .map(TripTrackerLocation::getStoppageOrder)
//                .filter(Objects::nonNull)
//                .min(Integer::compareTo)
//                .orElse(null);
//    }
//    private TripEventsKafkaMessageDTO.ETA buildEtaFromPolyline(
//            ConfirmDestinationStoppageRequest request,
//            Integer nextStop
//    ) {
//        EtaWithPolylineResponseDTO.Route segment = null;
//
//        try {
//            if (request.getEtaWithPolyline() != null) {
//                segment = getSegmentFromPolyline(request.getEtaWithPolyline().getRoutes(), nextStop);
//            }
//        } catch (Exception ex) {
//            log.warn("[{}] failed to extract segment: {}", "confirmDestinationStoppage", ex.getMessage());
//        }
//
//        return TripEventsKafkaMessageDTO.ETA.builder()
//                .timeUnit(request.getEtaWithPolyline() != null ? request.getEtaWithPolyline().getTimeUnit() : null)
//                .distanceUnit(request.getEtaWithPolyline() != null ? request.getEtaWithPolyline().getDistanceUnit() : null)
//                .dropOffEta(segment != null ? segment.getDuration() : null)
//                .dropOffDistance(segment != null ? segment.getDistance() : null)
//                .build();
//    }
//
//    public TripEventsKafkaMessageDTO buildNotifyDestinationChange(
//            ConfirmDestinationStoppageRequest request,
//            TripTracker tracker,
//            TripStatus status,
//            EtaWithPolylineResponseDTO etaWithPolyline,
//            TripEventsKafkaMessageDTO.ETA eta,
//            Integer nextStop,
//            List<TripTrackerLocation> locations
//    ) {
//
//        log.info("Notify passenger: destination/stoppage updated for trip {}", request.getTripId());
//
//        List<TripEventsKafkaMessageDTO.RouteNameDTO> routeNames = mapLocationsToRouteNames(locations);
//
//        List<TripTrackerLocationDTO> locationDTOS = locations
//                        .stream()
//                        .filter(l -> !l.getLocationType().equals(LocationType.NEW_CURRENT_LOCATION))
//                        .map(l -> {
//                            TripTrackerLocationDTO loc = new TripTrackerLocationDTO();
//                            BeanUtils.copyProperties(l, loc);
//                            return loc;
//                        })
//                        .toList();
//        UserDetailsResponse userInfo = tracker.getSocketMetadata().getUserInfo();
//
//        return TripEventsKafkaMessageDTO.builder()
//                .tripId(request.getTripId())
//                .tripRequestId(tracker.getTripRequestId())
//                .tripSearchId(tracker.getTripSearchId())
//                .userId(tracker.getUserId())
//                .driverId(tracker.getPairedDriverId())
//                .tripStatus(status)
//                .finalAgreedFare(tracker.getFare().getFinalAgreedFare())
//                .subTripStatus(TripStatus.DESTINATION_UPDATED.name())
//                .nextStop(nextStop)
//                .routesName(routeNames)
//                .eta(eta)
//                .etaWithPolyline(etaWithPolyline)
//                .assignedVehicle(buildVehicleDTO(tracker))
//                .newFare(request.getNewFare())
//                .locations(locationDTOS)
//                .userInfo(userInfo)
//                .driverInfo(tracker.getSocketMetadata().getDriverInfo())
//                .build();
//    }
//
//    private VehicleDTO buildVehicleDTO(TripTracker tracker) {
//        return VehicleDTO.builder()
//                .serviceType(tracker.getService().getServiceType())
//                .serviceOption(tracker.getService().getServiceOption())
//                .name(tracker.getVehicleName())
//                .brand(tracker.getVehicleBrand())
//                .model(tracker.getVehicleModel())
//                .color(tracker.getVehicleColor())
//                .year(tracker.getVehicleYear())
//                .numberPlate(tracker.getNumberPlate())
//                .build();
//    }
//
//
//    /**
//     * Map LocationDTO -> TripTrackerLocation entity.
//     */
//    private TripTrackerLocation mapLocationDtoToEntity(TripTracker tripTracker,
//                                                       LocationDTO dto,
//                                                       LocationType locationType) {
//
//        return TripTrackerLocation.builder()
//                .tripTracker(tripTracker)
//                .locationType(locationType)
//                .latitude(dto.getLatitude())
//                .longitude(dto.getLongitude())
//                .address(dto.getAddress())
//                .geocodeName(dto.getGeocodeName())
//                .category(dto.getCategory())
//                .source(dto.getSource())
//                .accuracy(dto.getAccuracy())
//                .placeId(dto.getPlaceId())
//                .stoppageOrder(dto.getStoppageOrder())
//                .build();
//    }
//
//    private EtaWithPolylineResponseDTO calculateEtaPolyline(
//            UpdateDestinationStoppageRequest request,
//            ServiceCriteriaDTO serviceDetails
//    ) {
//        EtaWithPolylineRequestDTO etaReq = mapToEtaWithPolyline(request, serviceDetails);
//        return etaService.calculateEtaWithPolyline(etaReq);
//    }
//
//    private static LatLng toLatLng(LocationDTO dto) {
//        return (dto == null) ? null : new LatLng(dto.getLatitude(), dto.getLongitude());
//    }
//
//    private static List<LatLng> toLatLngList(List<LocationDTO> dtos) {
//        return (dtos == null)
//                ? Collections.emptyList()
//                : dtos.stream().map(TripTrackerServiceImplV1::toLatLng).toList();
//    }
//
//    public EtaWithPolylineRequestDTO mapToEtaWithPolyline(
//            UpdateDestinationStoppageRequest request,
//            ServiceCriteriaDTO serviceDetails
//    ) {
//        return EtaWithPolylineRequestDTO.builder()
//                .service(serviceDetails)
//                .origin(toLocation(request.getCurrentLocation()))
//                .destination(toLocation(request.getDrop()))
//                .mode("DRIVE")
//                .waypoints(buildWaypointList(request.getStoppages()))
//                .build();
//    }
//
//    private EtaWithPolylineRequestDTO.Location toLocation(LocationDTO dto) {
//        return EtaWithPolylineRequestDTO.Location.builder()
//                .latitude(dto.getLatitude())
//                .longitude(dto.getLongitude())
//                .build();
//    }
//
//    private List<EtaWithPolylineRequestDTO.Waypoint> buildWaypointList(
//            List<LocationDTO> stoppages
//    ) {
//        if (stoppages == null) return Collections.emptyList();
//
//        return stoppages.stream()
//                .map(st -> EtaWithPolylineRequestDTO.Waypoint.builder()
//                        .stoppage(toLocation(st))
//                        .waypointOrder(st.getStoppageOrder())
//                        .build())
//                .toList();
//    }
//
//    private ChangeDestinationFareRequest buildFareRequest(
//            TripTracker tracker,
//            ServiceCriteriaDTO updatedServiceDetails,
//            EtaWithPolylineResponseDTO eta,
//            String token) {
//        AvailablePromoRulesDTO promo =
//                tracker.getPromo() != null ? tracker.getPromo().getAvailablePromoRule() : null;
//
//        ZoneInfoDTO zoneInfo = new ZoneInfoDTO();
//
//        List<TripTrackerLocation> locations = tracker.getLocations();
//
//        populateZoneInfo(locations, zoneInfo, token);
//
//        double completedDistance = getCompletedDistanceByDriver(tracker, token);
//
//        return ChangeDestinationFareRequest.builder()
//                .tripId(tracker.getTripId())
//                .tripSearchId(tracker.getTripSearchId())
//                .timeUnit(tracker.getEta().getTimeUnit())
//                .distanceUnit(tracker.getEta().getDistanceUnit())
//                .userId(tracker.getUserId())
//                .service(updatedServiceDetails)
//                .surgeMultiplier(1.0)
//                .pickupEta((double) tracker.getEta().getPickUpEta())
//                .pickupDistance(tracker.getEta().getPickUpDistance())
//                .plannedDropoffEta((double) tracker.getEta().getDropOffEta())
//                .plannedDropoffDistance(tracker.getEta().getFinalDropOffDistance())
//                .completedDistance(completedDistance)
//                .completedDuration(
//                        (double) Duration.between(tracker.getStartedAt(),  DateTimeUtils.createInstantNow()).toMinutes()
//                )
//                .newDropoffEta(eta.getDuration())
//                .newDropoffDistance(eta.getDistance())
//                .promoRule(promo)
//                .interCityDistrictCode("") //TODO: need to get actual district code if trip type is intercity
//                .zoneInfo(zoneInfo)
//                .build();
//    }
//
//    private UpdateDestinationStoppageResponse buildUpdateResponse(
//            UpdateDestinationStoppageRequest request,
//            ServiceCriteriaDTO serviceDetails,
//            EtaWithPolylineResponseDTO eta,
//            ChangeDestinationFareResponse fareResponse
//    ) {
//        return UpdateDestinationStoppageResponse.builder()
//                .tripId(request.getTripId())
//                .currentLocation(request.getCurrentLocation())
//                .drop(request.getDrop())
//                .stoppages(request.getStoppages())
//                .newFare(fareResponse.getSuggestedFare())
//                .etaWithPolyline(eta)
//                .serviceDetails(serviceDetails)
//                .build();
//    }
//
//    public void populateZoneInfo(List<TripTrackerLocation> locations, ZoneInfoDTO zoneInfo, String token) {
//        final String method = "getZoneInfo";
//        try {
//            if (locations == null || locations.isEmpty()) {
//                log.warn("{}::{} - No locations found, skipping zone info", CLASS_NAME, method);
//                return;
//            }
//
//            log.info("{}::{} - Fetching zone info from trip tracker locations", CLASS_NAME, method);
//
//            Map<LocationType, List<TripTrackerLocation>> locationMap =
//                    locations.stream()
//                            .filter(loc -> Boolean.TRUE.equals(loc.getActive()))
//                            .collect(Collectors.groupingBy(TripTrackerLocation::getLocationType));
//
//
//
//            // SOURCE
//            zoneInfo.setSourceLocation(
//                    getZoneInfoWithOrder(getFirst(locationMap.get(LocationType.SOURCE_LOCATION)), token)
//            );
//
//            // PICKUP
//            zoneInfo.setPickup(
//                    getZoneInfoWithOrder(getFirst(locationMap.get(LocationType.PICKUP)), token)
//            );
//
//            // DROP
//            zoneInfo.setDrop(
//                    getZoneInfoWithOrder(getFirst(locationMap.get(LocationType.DROP)), token)
//            );
//
//            // DESTINATION
//            zoneInfo.setDestination(
//                    getZoneInfoWithOrder(getFirst(locationMap.get(LocationType.DESTINATION)), token)
//            );
//
//            if (locationMap.containsKey(LocationType.STOPPAGE)) {
//
//                List<ZoneCityCountryResponseWithOrderDTO> stoppages =
//                        locationMap.get(LocationType.STOPPAGE)
//                                .stream()
//                                .sorted(Comparator.comparing(
//                                        TripTrackerLocation::getStoppageOrder,
//                                        Comparator.nullsLast(Integer::compareTo)))
//                                .map(loc -> getZoneInfoWithOrder(loc, token))
//                                .filter(Objects::nonNull)
//                                .collect(Collectors.toList());
//
//                zoneInfo.setStoppages(stoppages);
//            }
//
//        } catch (Exception e) {
//            log.error("{}::{} - Failed to fetch zone info", CLASS_NAME, method, e);
//            // TODO: graceful fallback
//        }
//    }
//
//    private ZoneCityCountryResponseWithOrderDTO getZoneInfoWithOrder(
//            TripTrackerLocation location, String token) {
//
//        if (location == null
//                || location.getLatitude() == null
//                || location.getLongitude() == null) {
//            return null;
//        }
//
//        List<ZoneCityCountryResponseDTO.ZoneCityCountryResponse> zoneResponses =
//                locationService.getZoneInfo(
//                        new ZoneCityCountryRequestDTO(
//                                new LatLng(location.getLatitude(), location.getLongitude())
//                        ),
//                        token
//                );
//
//        List<ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse> responsesWithOrder =
//                new ArrayList<>();
//
//        for (ZoneCityCountryResponseDTO.ZoneCityCountryResponse src : zoneResponses) {
//
//            ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse target =
//                    new ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse();
//
//            // 1️⃣ Simple field
//            target.setServiceType(src.getServiceType());
//
//            // 2️⃣ Country
//            if (src.getCountry() != null) {
//                ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse.CountryDTO country =
//                        new ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse.CountryDTO();
//                BeanUtils.copyProperties(src.getCountry(), country);
//                target.setCountry(country);
//            }
//
//            // 3️⃣ City
//            if (src.getCity() != null) {
//                ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse.CityDTO city =
//                        new ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse.CityDTO();
//                BeanUtils.copyProperties(src.getCity(), city);
//                target.setCity(city);
//            }
//
//            // 4️⃣ Zone list
//            if (src.getZoneList() != null) {
//                List<ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse.ZoneDTO> zones =
//                        src.getZoneList().stream()
//                                .map(z -> ZoneCityCountryResponseWithOrderDTO.ZoneCityCountryResponse.ZoneDTO.builder()
//                                        .id(z.getId())
//                                        .name(z.getName())
//                                        .code(z.getCode())
//                                        .build())
//                                .collect(Collectors.toList());
//
//                target.setZoneList(zones);
//            }
//            responsesWithOrder.add(target);
//        }
//
//        ZoneCityCountryResponseWithOrderDTO result = new ZoneCityCountryResponseWithOrderDTO();
//        result.setZoneCityCountryResponses(responsesWithOrder);
//        result.setStoppageOrder(location.getStoppageOrder());
//
//        return result;
//    }
//
//    private TripTrackerLocation getFirst(List<TripTrackerLocation> locations) {
//        return (locations == null || locations.isEmpty()) ? null : locations.get(0);
//    }
//
//    private void populateZoneInfo(TripTracker tracker, ZoneInfoDTO zoneInfo, String token) {
//        final String method = "getZoneInfo";
//        try {
//            log.info("{}::{} - Fetching zone info for tripId={}", CLASS_NAME, method, tracker.getTripId());
//            List<TripTrackerLocation> locations = tracker.getLocations()
//                    .stream()
//                    .filter(TripTrackerLocation::getActive)
//                    .filter(l ->
//                            !l.getLocationType().equals(LocationType.NEW_CURRENT_LOCATION)
//                    )
//                    .toList();
//            zoneInfo.setSourceLocation(getZoneInfoForLocationType(locations, LocationType.SOURCE_LOCATION, token));
//            zoneInfo.setPickup(getZoneInfoForLocationType(locations, LocationType.PICKUP, token));
//            zoneInfo.setDrop(getZoneInfoForLocationType(locations, LocationType.DROP, token));
//            zoneInfo.setDestination(getZoneInfoForLocationType(locations, LocationType.DESTINATION, token));
//
//            List<TripTrackerLocation> stoppageLocations = locations.stream()
//                    .filter(l -> l.getLocationType() == LocationType.STOPPAGE && l.getActive())
//                    .toList();
//
//            if (!stoppageLocations.isEmpty()) {
//                List<ZoneCityCountryResponseWithOrderDTO> stoppages = new ArrayList<>();
//                for (TripTrackerLocation stoppage : stoppageLocations) {
//                    stoppages.add(getZoneInfoWithOrder(stoppage, token));
//                }
//                zoneInfo.setStoppages(stoppages);
//            }
//
//            log.info("{}::{} - Zone info fetched successfully for tripId={}", CLASS_NAME, method, tracker.getTripId());
//        } catch (Exception e) {
//            log.error("{}::{} - Failed to fetch zone info for tripId={}", CLASS_NAME, method, tracker.getTripId(), e);
//            //TODO: Handle zone info fetch failure gracefully
//        }
//    }
//
//    private ZoneCityCountryResponseWithOrderDTO getZoneInfoForLocationType(List<TripTrackerLocation> locations, LocationType locationType, String token) {
//        TripTrackerLocation location = locations.stream()
//                .filter(l -> l.getLocationType() == locationType && l.getActive())
//                .findFirst()
//                .orElse(null);
//
//        return getZoneInfoWithOrder(location, token);
//    }
//
//    private double getCompletedDistanceByDriver(TripTracker tracker, String token) {
//        return tripDistanceService.calculateTripDistanceWithMapMatching(tracker.getPairedDriverId(),
//                tracker.getGotoPickUpAt(),
//                 DateTimeUtils.createInstantNow(),
//                tracker.getTripId(),
//                csvRoadNetworkLoader,
//                token
//        ) / 1000.0;
//    }
//
//    private double getCompletedDistanceByDriverForTripEnd(TripTracker tracker, String token, DriverStatusEndRequest driverStatusEndRequest) {
//        return tripDistanceService.calculateTripDistanceWithMapMatching(tracker.getPairedDriverId(),
//                tracker.getStartedAt(),
//                 DateTimeUtils.createInstantNow(),
//                tracker.getTripId(),
//                csvRoadNetworkLoader,
//                token,
//                driverStatusEndRequest.getLatitude(),
//                driverStatusEndRequest.getLongitude()
//        ) / 1000.0;
//    }
//
//    public Optional<CityCountryInfo> extractCityCountry(
//            ZoneCityCountryResponseWithOrderDTO location,
//            ServiceType serviceType
//    ) {
//        return Optional.ofNullable(location)
//                .map(ZoneCityCountryResponseWithOrderDTO::getZoneCityCountryResponses)
//                .orElse(List.of())
//                .stream()
//                .filter(resp -> serviceType == resp.getServiceType())
//                .findFirst()
//                .map(resp -> new CityCountryInfo(
//                        resp.getCity().getCode(),
//                        resp.getCountry().getCode()
//                ));
//    }
//
//    @Override
//    public TripStatusResponseDTO ongoingTripStatus(TripStatusRequestDTO tripStatusRequestDTO) {
//         TripStatusResponseDTO tripStatusResponseDTO = new TripStatusResponseDTO();
//
//         if(tripStatusRequestDTO.getUserType().equalsIgnoreCase("USER")) {
//             TripTracker tracker = tripTrackerRepository.findRunningTripByUserId(tripStatusRequestDTO.getUserId());
//
//             tripStatusResponseDTO.setHasOngoingTrip(tracker != null);
//         }
//
//         else if(tripStatusRequestDTO.getUserType().equalsIgnoreCase("DRIVER")) {
//
//             List<TripTracker> trackers = tripTrackerRepository.findRunningTripByDriverId(tripStatusRequestDTO.getUserId());
//             TripTracker tracker = trackers.stream()
//                     .filter((Objects::nonNull))
//                     .filter(trip -> trip.getPairedAt() != null)
//                     .min(Comparator.comparing(TripTracker::getPairedAt))
//                     .orElse(null);
//
//             tripStatusResponseDTO.setHasOngoingTrip(tracker != null);
//         }
//
//         return tripStatusResponseDTO;
//
//    }
//
//
//}
