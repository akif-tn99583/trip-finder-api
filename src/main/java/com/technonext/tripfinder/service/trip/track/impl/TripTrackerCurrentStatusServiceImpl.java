package com.technonext.tripfinder.service.trip.track.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.tripfinder.cache.service.TripParticipantStatusCache;
import com.technonext.tripfinder.constants.EtaConstants;
import com.technonext.tripfinder.enam.LocationType;
import com.technonext.tripfinder.enam.TripStatus;
import com.technonext.tripfinder.mapper.EtaWithPolylineRequestConverter;
import com.technonext.tripfinder.mapper.TripEndKafkaMessageConverter;
import com.technonext.tripfinder.model.dto.LatLng;
import com.technonext.tripfinder.model.dto.TripEtaState;
import com.technonext.tripfinder.model.dto.request.*;
import com.technonext.tripfinder.model.dto.response.EtaWithPolylineResponseDTO;
import com.technonext.tripfinder.model.dto.response.ParticipantResponseDTO;
import com.technonext.tripfinder.model.dto.response.UserDetailsResponse;
import com.technonext.tripfinder.model.entity.DriverLocation;
import com.technonext.tripfinder.model.entity.TripTracker;
import com.technonext.tripfinder.model.entity.TripTrackerLocation;
import com.technonext.tripfinder.publishers.TripEventsPublisher;
import com.technonext.tripfinder.repository.TripTrackerRepository;
import com.technonext.tripfinder.service.integration.EtaService;
import com.technonext.tripfinder.service.trip.track.TripTrackerCurrentStatusService;
import com.technonext.tripfinder.utils.DateTimeUtils;
import com.technonext.tripfinder.utils.DistanceCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static com.technonext.tripfinder.constants.EtaConstants.MAX_IDLE_BEFORE_RECALCULATION;
import static com.technonext.tripfinder.constants.EtaConstants.MAX_ROUTE_DEVIATION_METERS;


@Service
@RequiredArgsConstructor
@Slf4j
public class TripTrackerCurrentStatusServiceImpl implements TripTrackerCurrentStatusService {

    private final TripTrackerRepository tripTrackerRepository;
    private final EtaService etaService;
    private final TripEventsPublisher tripEventsPublisher;
    private final TripParticipantStatusCache tripParticipantStatusCache;
    private final ObjectMapper objectMapper;

    @Override
    public TripTrackerDTO tripStatusById(UserTripStatusRequestDTO request) {

        TripTracker tripTracker = findRunningTrip(request);

        if (tripTracker == null) {
            return null;
        }

        log.info("Found running trip for {} {}: tripId={}",
                request.getUserType(),
                request.getUserId(),
                tripTracker.getTripId());

        buildCurrentStatusData(request, tripTracker);

        return TripEndKafkaMessageConverter.toDTO(tripTracker);
        //return tripTracker.getSocketMetadata();
    }

    private TripTracker findRunningTrip(UserTripStatusRequestDTO request) {
        List<TripTracker> trips;
        if ("DRIVER".equalsIgnoreCase(request.getUserType())) {
            trips = tripTrackerRepository.findRunningTripByDriverId(request.getUserId());
            // Return the first trip sorted by gotoPickUpAt
            return trips.stream()
                    .filter((Objects::nonNull))
                    .filter(trip -> trip.getGotoPickUpAt() != null)
                    .min(Comparator.comparing(TripTracker::getGotoPickUpAt))
                    .orElse(null);
        } else {
            return tripTrackerRepository.findRunningTripByUserId(request.getUserId());
        }
    }

    private void buildCurrentStatusData(UserTripStatusRequestDTO request, TripTracker tripTracker) {

        if (tripTracker.getStatus() == TripStatus.GO_TO_PICKUP) {
            handleGoToPickup(tripTracker);
            return;
        }

        if (tripTracker.getStatus() == TripStatus.START) {
            handleTripStart(request, tripTracker);
            return;
        }

        if (tripTracker.getStatus() == TripStatus.STOPPAGE) {
            handleTripStoppage(request, tripTracker);
        }
    }

    private void handleGoToPickup(TripTracker tripTracker) {

        DriverLocation driverLocation = new DriverLocation();
        driverLocation.setLatitude(tripTracker.getDriverCurrentLat());
        driverLocation.setLongitude(tripTracker.getDriverCurrentLng());

        handleOnDemandTrip(
                tripTracker.getSocketMetadata(),
                tripTracker,
                driverLocation
        );
    }

    private void handleTripStart(UserTripStatusRequestDTO request, TripTracker tripTracker) {

        EtaWithPolylineResponseDTO etaResp =
                calculateDropEta(request.getLatitude(),request.getLongitude(), tripTracker);

        Integer nextStoppage = null;
        if (etaResp.getRoutes() != null && !etaResp.getRoutes().isEmpty() && etaResp.getRoutes().size() > 1) {
            nextStoppage = 1;
        }

        EtaWithPolylineResponseDTO.Route route =
                getSegmentFromPolyline(etaResp.getRoutes(), nextStoppage);

        TripEventsKafkaMessageDTO.ETA eta = TripEventsKafkaMessageDTO.ETA.builder()
                .timeUnit(etaResp.getTimeUnit())
                .distanceUnit(etaResp.getDistanceUnit())
                .dropOffEta(route != null ? route.getDuration() : null)
                .dropOffDistance(route != null ? route.getDistance() : null)
                .build();

        TripEventsKafkaMessageDTO dto = notifyToWebSocketTripStart(
                tripTracker,
                TripStatus.START,
                etaResp,
                eta,
                nextStoppage
        );

        tripTracker.setSocketMetadata(dto);
        tripTrackerRepository.save(tripTracker);
        tripEventsPublisher.publish(tripTracker.getTripId(), dto);
    }

    private void handleTripStoppage(UserTripStatusRequestDTO request, TripTracker tripTracker) {

        Integer maxStoppage = getMaxStoppageOrder(tripTracker);

        Integer nextStoppage =
                tripTracker.getStoppageOrder() < maxStoppage
                        ? tripTracker.getStoppageOrder() + 1
                        : null;

        EtaWithPolylineResponseDTO etaResp =
                calculateDropEta(request.getLatitude(),request.getLongitude(), tripTracker);

        EtaWithPolylineResponseDTO.Route route =
                getSegmentFromPolyline(etaResp.getRoutes(), nextStoppage);

        TripEventsKafkaMessageDTO.ETA eta = TripEventsKafkaMessageDTO.ETA.builder()
                .timeUnit(etaResp.getTimeUnit())
                .distanceUnit(etaResp.getDistanceUnit())
                .dropOffEta(route != null ? route.getDuration() : null)
                .dropOffDistance(route != null ? route.getDistance() : null)
                .build();

        TripEventsKafkaMessageDTO dto = notifyToWebSocketTripStoppage(
                tripTracker,
                TripStatus.STOPPAGE,
                etaResp,
                eta,
                nextStoppage
        );

        tripTracker.setSocketMetadata(dto);
        tripTrackerRepository.save(tripTracker);
        tripEventsPublisher.publish(tripTracker.getTripId(), dto);
    }

    public EtaWithPolylineResponseDTO calculateDropEta(
            Double latitude,
            Double longitude,
            TripTracker tripTracker
    ) {

        int currentStoppageOrder;
        if(tripTracker.getStatus() == TripStatus.STOPPAGE){
            currentStoppageOrder = tripTracker.getStoppageOrder();
        } else {
            currentStoppageOrder = 0;
        }

        PolylineRequestDTO polylineRequest = new PolylineRequestDTO();

        polylineRequest.setOrigin(
                new PolylineRequestDTO.Location(
                        latitude,
                        longitude
                )
        );

        List<PolylineRequestDTO.Waypoint> waypoints = new ArrayList<>();

        if(tripTracker.getStatus() == TripStatus.GO_TO_PICKUP){
            tripTracker.getLocations().stream()
                    .filter(TripTrackerLocation::getActive)
                    .forEach(l -> {

                        if (l.getLocationType() == LocationType.PICKUP) {
                            polylineRequest.setDestination(
                                    new PolylineRequestDTO.Location(l.getLatitude(), l.getLongitude())
                            );
                        }

                    });
        }else{
            tripTracker.getLocations().stream()
                    .filter(TripTrackerLocation::getActive)
                    .filter(t-> Boolean.FALSE.equals(t.getCompleted()))
                    .forEach(l -> {

                        if (l.getLocationType() == LocationType.DROP) {
                            polylineRequest.setDestination(
                                    new PolylineRequestDTO.Location(l.getLatitude(), l.getLongitude())
                            );
                        }

                        if (l.getLocationType() == LocationType.STOPPAGE &&
                                l.getStoppageOrder() > currentStoppageOrder) {

                            PolylineRequestDTO.Waypoint wp = new PolylineRequestDTO.Waypoint();
                            wp.setWaypointOrder(l.getStoppageOrder());
                            wp.setStoppage(
                                    new PolylineRequestDTO.Location(l.getLatitude(), l.getLongitude())
                            );
                            waypoints.add(wp);
                        }
                    });

        }

        polylineRequest.setWaypoints(waypoints);

        ServiceCriteriaDTO service = new ServiceCriteriaDTO();
        BeanUtils.copyProperties(tripTracker.getService(), service);

        EtaWithPolylineRequestDTO etaReq =
                EtaWithPolylineRequestConverter.toDto(polylineRequest, service);

        return etaService.calculateEtaWithPolyline(etaReq);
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

    private EtaWithPolylineResponseDTO.Route getSegmentFromPolyline(List<EtaWithPolylineResponseDTO.Route> routes, Integer stoppageOrder) {
        if (routes == null || routes.isEmpty()) {
            return null;
        }
        return routes.stream()
                .filter(s -> Objects.equals(s.getWaypointOrder(), stoppageOrder))
                .findFirst()
                .orElse(null);
    }

    public TripEventsKafkaMessageDTO notifyToWebSocketTripStart(TripTracker tripTracker, TripStatus status, EtaWithPolylineResponseDTO etaWithPolyline, TripEventsKafkaMessageDTO.ETA eta, Integer nextStop) {
        log.info("Notifying passenger that driver {} has arrived for trip {}", tripTracker.getPairedDriverId(), tripTracker.getTripId());

        List<TripEventsKafkaMessageDTO.RouteNameDTO> routeNameDTOS = tripTracker.getSocketMetadata().getRoutesName();

        List<TripTrackerLocationDTO> locations = new ArrayList<>();
        tripTracker.getLocations()
                .stream()
                .filter(TripTrackerLocation::getActive)
                .filter(l -> l.getLocationType() != LocationType.NEW_CURRENT_LOCATION)
                .forEach( l -> {
                    TripTrackerLocationDTO loc = new TripTrackerLocationDTO();
                    BeanUtils.copyProperties(l, loc);
                    locations.add(loc);
                });
        UserDetailsResponse userInfo = tripTracker.getSocketMetadata().getUserInfo();
        TripEventsKafkaMessageDTO.DriverInfo driverInfo = tripTracker.getSocketMetadata().getDriverInfo();

        TripEventsKafkaMessageDTO tripEvent = TripEventsKafkaMessageDTO.builder()
                .tripId(tripTracker.getTripId())
                .tripRequestId(tripTracker.getTripRequestId())
                .tripSearchId(tripTracker.getTripSearchId())
                .userId(tripTracker.getUserId())
                .driverId(tripTracker.getPairedDriverId())
                .tripStatus(status)
                .finalAgreedFare(tripTracker.getFare().getFinalAgreedFare())
                .stoppageOrder(tripTracker.getSocketMetadata().getStoppageOrder())
                .nextStop(nextStop)
                .routesName(routeNameDTOS)
                .assignedVehicle(VehicleDTO.builder()
                        .serviceType(tripTracker.getService().getServiceType())
                        .serviceOption(tripTracker.getService().getServiceOption())
                        .name(tripTracker.getVehicleName())
                        .brand(tripTracker.getVehicleBrand())
                        .model(tripTracker.getVehicleModel())
                        .color(tripTracker.getVehicleColor())
                        .year(tripTracker.getVehicleYear())
                        .numberPlate(tripTracker.getNumberPlate())
                        .build())
                .eta(eta)
                .etaWithPolyline(etaWithPolyline)
                .locations(locations)
                .userInfo(userInfo)
                .driverInfo(driverInfo)
                .build();

        return tripEvent;
    }

    public TripEventsKafkaMessageDTO notifyToWebSocketTripStoppage(TripTracker tripTracker, TripStatus status, EtaWithPolylineResponseDTO etaWithPolyline, TripEventsKafkaMessageDTO.ETA eta, Integer nextStop) {
        log.info("Notifying passenger that driver {} has arrived at stoppage {} for trip {}", tripTracker.getPairedDriverId(), tripTracker.getStoppageOrder(), tripTracker.getTripId());
        List<TripEventsKafkaMessageDTO.RouteNameDTO> routeNameDTOS = tripTracker.getSocketMetadata().getRoutesName();

        List<TripTrackerLocationDTO> locations = new ArrayList<>();
        tripTracker.getLocations()
                .stream()
                .filter(TripTrackerLocation::getActive)
                .filter(l -> l.getLocationType() != LocationType.NEW_CURRENT_LOCATION)
                .forEach( l -> {
                    TripTrackerLocationDTO loc = new TripTrackerLocationDTO();
                    BeanUtils.copyProperties(l, loc);
                    locations.add(loc);
                });
        UserDetailsResponse userInfo = tripTracker.getSocketMetadata().getUserInfo();
        TripEventsKafkaMessageDTO.DriverInfo driverInfo = tripTracker.getSocketMetadata().getDriverInfo();

        TripEventsKafkaMessageDTO tripEvent = TripEventsKafkaMessageDTO.builder()
                .tripId(tripTracker.getTripId())
                .tripRequestId(tripTracker.getTripRequestId())
                .tripSearchId(tripTracker.getTripSearchId())
                .userId(tripTracker.getUserId())
                .driverId(tripTracker.getPairedDriverId())
                .tripStatus(status)
                .finalAgreedFare(tripTracker.getFare().getFinalAgreedFare())
                .stoppageOrder(tripTracker.getStoppageOrder())
                .nextStop(nextStop)
                .routesName(routeNameDTOS)
                .assignedVehicle(VehicleDTO.builder()
                        .serviceType(tripTracker.getService().getServiceType())
                        .serviceOption(tripTracker.getService().getServiceOption())
                        .name(tripTracker.getVehicleName())
                        .brand(tripTracker.getVehicleBrand())
                        .model(tripTracker.getVehicleModel())
                        .color(tripTracker.getVehicleColor())
                        .year(tripTracker.getVehicleYear())
                        .numberPlate(tripTracker.getNumberPlate())
                        .build())
                .eta(eta)
                .etaWithPolyline(etaWithPolyline)
                .locations(locations)
                .userInfo(userInfo)
                .driverInfo(driverInfo)
                .build();

        return tripEvent;
    }

    private void handleOnDemandTrip(TripEventsKafkaMessageDTO dto,
                                    TripTracker tripTracker,
                                    DriverLocation driverLocation) {
        List<TripEventsKafkaMessageDTO.RouteNameDTO> routeNameDTOS = tripTracker.getSocketMetadata().getRoutesName();

        EtaWithPolylineResponseDTO etaResp = calculateDropEta(driverLocation.getLatitude(), driverLocation.getLongitude(), tripTracker);

        TripEventsKafkaMessageDTO.ETA eta = TripEventsKafkaMessageDTO.ETA.builder()
                .timeUnit(etaResp.getTimeUnit())
                .distanceUnit(etaResp.getDistanceUnit())
                .pickUpEta(etaResp.getDuration())
                .pickUpDistance(etaResp.getDistance())
                .build();

        List<TripTrackerLocationDTO> locations = new ArrayList<>();
        tripTracker.getLocations()
                .stream()
                .filter(TripTrackerLocation::getActive)
                .filter(l -> l.getLocationType() != LocationType.NEW_CURRENT_LOCATION)
                .forEach( l -> {
                    TripTrackerLocationDTO loc = new TripTrackerLocationDTO();
                    BeanUtils.copyProperties(l, loc);
                    locations.add(loc);
                });
        UserDetailsResponse userInfo = tripTracker.getSocketMetadata().getUserInfo();
        TripEventsKafkaMessageDTO.DriverInfo driverInfo = tripTracker.getSocketMetadata().getDriverInfo();

        dto.setRoutesName(routeNameDTOS);
        dto.setEta(eta);
        dto.setEtaWithPolyline(etaResp);
        dto.setFinalAgreedFare(tripTracker.getFare().getFinalAgreedFare());
        dto.setLocations(locations);
        dto.setUserInfo(userInfo);
        dto.setDriverInfo(driverInfo);
    }


    public void processEtaUpdate(ParticipantResponseDTO onTripDriverLocationEvent, String tripId) throws JsonProcessingException {

        TripTracker tripTracker = tripTrackerRepository.findByTripId(tripId);

        if(tripTracker == null){
            log.info("Trip {} not found. ETA not processed", tripId);
            return;
        }

        if(!isEtaProcessable(tripTracker.getStatus()))
        {
            log.info("ETA not processed for trip {} as it is not in a state where ETA can be calculated", tripId);
            return;
        }

        TripEtaState state =
                getOrCreateTripEtaState(onTripDriverLocationEvent, tripTracker);

        tripParticipantStatusCache.addTripStateByTripId(tripId, state);

        log.info(objectMapper.writeValueAsString(state));
    }

    private TripEtaState getOrCreateTripEtaState(
            ParticipantResponseDTO event,
            TripTracker tripTracker
    ) {

        String tripId = tripTracker.getTripId();

        TripEtaState tripEtaState = tripParticipantStatusCache.getTripStateByTripId(tripId);

        double lat = event.getLocation().getLatitude();
        double lng = event.getLocation().getLongitude();

        // First time creation
        if (tripEtaState == null) {

            log.info("🆕 Creating TripEtaState | tripId={}", tripId);

            EtaWithPolylineResponseDTO etaResp = calculateDropEta(
                            lat, lng, tripTracker
                    );

            tripEtaState = buildInitialState(tripTracker, etaResp, lat, lng);
            TripEventsKafkaMessageDTO.ETA eta = mapEta(tripEtaState);
            notifyToWebSocketForETAUpdate(tripTracker, tripTracker.getStatus(), etaResp, eta, new TripEventsKafkaMessageDTO());
            return tripEtaState;
        }

        // Trip status changed → rebuild
        if (tripEtaState.getTripStatus()
                != tripTracker.getStatus()) {

            log.info("🔄 Rebuilding TripEtaState due to status change | tripId={}", tripId);

            EtaWithPolylineResponseDTO etaResp = calculateDropEta(
                            lat, lng, tripTracker
                    );

            tripEtaState = buildInitialState(tripTracker, etaResp, lat, lng);
            TripEventsKafkaMessageDTO.ETA eta = mapEta(tripEtaState);
            notifyToWebSocketForETAUpdate(tripTracker, tripTracker.getStatus(), etaResp, eta, new TripEventsKafkaMessageDTO());
            return tripEtaState;
        }

        // Continue with Redis state
        return processPing(event, tripEtaState, tripTracker);
    }

    private TripEtaState processPing(ParticipantResponseDTO ping, TripEtaState state, TripTracker tripTracker)  {


        if (shouldRecalculate(state, ping)) {
            EtaWithPolylineResponseDTO etaWithPolylineResponseDTO = calculateDropEta(
                    ping.getLocation().getLatitude(),
                    ping.getLocation().getLongitude(),
                    tripTracker
            );

            TripEtaState tripEtaState = buildInitialState(
                    tripTracker,
                    etaWithPolylineResponseDTO,
                    ping.getLocation().getLatitude(),
                    ping.getLocation().getLongitude()
            );
            TripEventsKafkaMessageDTO.ETA eta = mapEta(tripEtaState);
            notifyToWebSocketForETAUpdate(tripTracker, tripTracker.getStatus(), etaWithPolylineResponseDTO, eta, new TripEventsKafkaMessageDTO());
            return tripEtaState;

        }

        //redis race condition check
        TripEtaState updatedTripState = tripParticipantStatusCache.getTripStateByTripId(tripTracker.getTripId());

        if (updatedTripState != null && updatedTripState.getLastUpdateTime().isAfter(state.getLastUpdateTime())) {

            log.info("Updating TripEtaState with updated ETA | tripId={}", tripTracker.getTripId());

            EtaWithPolylineResponseDTO updatedEtaResp = calculateDropEta(
                    ping.getLocation().getLatitude(),
                    ping.getLocation().getLongitude(), tripTracker
            );

            updatedTripState = buildInitialState(tripTracker, updatedEtaResp, ping.getLocation().getLatitude(),
                    ping.getLocation().getLongitude());

            TripEventsKafkaMessageDTO.ETA updatedEta = mapEta(updatedTripState);
            notifyToWebSocketForETAUpdate(tripTracker, tripTracker.getStatus(), updatedEtaResp, updatedEta, new TripEventsKafkaMessageDTO());
            return updatedTripState;

        }

        //still update
        EtaWithPolylineResponseDTO etaWithPolylineResponseDTO = calculateDropEta(
                ping.getLocation().getLatitude(),
                ping.getLocation().getLongitude(),
                tripTracker
        );

        TripEtaState tripEtaState = buildInitialState(
                tripTracker,
                etaWithPolylineResponseDTO,
                ping.getLocation().getLatitude(),
                ping.getLocation().getLongitude()
        );
        TripEventsKafkaMessageDTO.ETA eta = mapEta(tripEtaState);
        notifyToWebSocketForETAUpdate(tripTracker, tripTracker.getStatus(), etaWithPolylineResponseDTO, eta, new TripEventsKafkaMessageDTO());
        return tripEtaState;

//        TripEtaState.RouteSegment segment =
//                state.getSegments().get(state.getCurrentSegmentIndex());
//
//        long elapsedSeconds =
//                Duration.between(state.getLastUpdateTime(),
//                        Instant.parse(ping.getTimestamp())).getSeconds();
//
//        LatLng lastLatLng = new LatLng(state.getLastLat(), state.getLastLng());
//        LatLng currentLatLng = new LatLng(ping.getLocation().getLatitude(), ping.getLocation().getLongitude());
//
//
//        double movedMeters = DistanceCalculator.calculateDistance(
//                lastLatLng, currentLatLng
//        );
//
//        if (movedMeters >= EtaConstants.MIN_MOVEMENT_METERS) {
//
//            double remainingDistance = segment.getRemainingDistance();
//
//            double ratio = remainingDistance > 0
//                    ? movedMeters / remainingDistance
//                    : 1.0;
//
//            segment.setRemainingDistance(
//                    Math.max(0,
//                            segment.getRemainingDistance() - movedMeters)
//            );
//
//            double updatedEta =
//                    segment.getRemainingEta()
//                            - segment.getRemainingEta() * ratio;
//
//            segment.setRemainingEta(safeEta(updatedEta));
//
//            state.setStopDurationSeconds(0);
//        }
//        // Stop
//        else {
//            state.setStopDurationSeconds(
//                    state.getStopDurationSeconds() + elapsedSeconds
//            );
//
//            if (state.getStopDurationSeconds()
//                    >= EtaConstants.STOP_THRESHOLD_SECONDS) {
//
//                double decayedEta =
//                        segment.getRemainingEta()
//                                * (1 + EtaConstants.STOP_DECAY_RATE);
//
//                segment.setRemainingEta(safeEta(decayedEta));
//            }
//        }
//
//        state.setLastLat(ping.getLocation().getLatitude());
//        state.setLastLng(ping.getLocation().getLongitude());
//        state.setLastUpdateTime(DateTimeUtils.createInstantNow());
//
//        state.getSegments().forEach(s ->
//                s.setRemainingEta(safeEta(s.getRemainingEta()))
//        );
//
//        TripEventsKafkaMessageDTO.ETA eta = mapEta(state);
//        EtaWithPolylineResponseDTO etaResp = mapEtaWithPolyline(state);



//        notifyToWebSocketForETAUpdate(tripTracker, tripTracker.getStatus(), etaResp, eta, new TripEventsKafkaMessageDTO());
//        return state;

    }


    public boolean shouldRecalculate(
            TripEtaState state,
            ParticipantResponseDTO ping
    ) {

        TripEtaState.RouteSegment segment =
                state.getSegments().get(state.getCurrentSegmentIndex());

        LatLng currentLatLng = new LatLng(ping.getLocation().getLatitude(), ping.getLocation().getLongitude());
        LatLng segmentEnd = new LatLng(segment.getEndLat(), segment.getEndLng());
        // 1️⃣ Route deviation
        double distanceToSegmentEnd = DistanceCalculator.calculateDistance(
                currentLatLng, segmentEnd
        );

        if (distanceToSegmentEnd > segment.getRemainingDistance()
                + MAX_ROUTE_DEVIATION_METERS) {
            return true;
        }

//        // 2️⃣ Long idle
//        if (state.getStopDurationSeconds() > MAX_IDLE_BEFORE_RECALCULATION) {
//            return true;
//        }

        //Throttle
        return state.getLastUpdateTime() == null
                || Duration.between(
                state.getLastUpdateTime(),
                Instant.parse(ping.getTimestamp())
        ).getSeconds() > MAX_IDLE_BEFORE_RECALCULATION;

    }

    private List<TripEtaState.RouteSegment> mapToRouteSegments(
            EtaWithPolylineResponseDTO etaResponse,
            int currentSegmentIndex
    ) {

        if (etaResponse == null || etaResponse.getRoutes() == null) {
            return Collections.emptyList();
        }

        return etaResponse.getRoutes()
                .stream()
                .map(route -> {

                    Integer order = route.getWaypointOrder();

                    boolean completed =
                            order != null && order < currentSegmentIndex;

                    return TripEtaState.RouteSegment.builder()
                            .order(order)
                            .remainingDistance(
                                    route.getDistance() != null ? route.getDistance() : 0.0
                            )
                            .remainingEta(
                                    route.getDuration() != null ? route.getDuration() : 0.0
                            )
                            .endLat(
                                    route.getEndLocation() != null &&
                                            route.getEndLocation().getLatitude() != null
                                            ? route.getEndLocation().getLatitude()
                                            : 0.0
                            )
                            .endLng(
                                    route.getEndLocation() != null &&
                                            route.getEndLocation().getLongitude() != null
                                            ? route.getEndLocation().getLongitude()
                                            : 0.0
                            )
                            .completed(completed)
                            .build();
                })
                .toList();
    }

    public TripEtaState buildInitialState(
            TripTracker tripTracker,
            EtaWithPolylineResponseDTO etaResponse,
            double lat,
            double lng
    ) {

        int currentSegmentIndex = 0;

        return TripEtaState.builder()
                .tripId(tripTracker.getTripId())
                .tripStatus(tripTracker.getStatus())
                .lastLat(lat)
                .lastLng(lng)
                .lastUpdateTime( DateTimeUtils.createInstantNow())
                .currentSegmentIndex(0)
                .stopDurationSeconds(0)
                .segments(
                        mapToRouteSegments(
                                etaResponse,
                                currentSegmentIndex
                        )
                )
                .build();
    }

    public boolean isEtaProcessable(TripStatus status) {
        return status == TripStatus.GO_TO_PICKUP
                || status == TripStatus.START || status == TripStatus.STOPPAGE;
    }

    public void notifyToWebSocketForETAUpdate(TripTracker tripTracker, TripStatus status, EtaWithPolylineResponseDTO etaWithPolyline, TripEventsKafkaMessageDTO.ETA eta, TripEventsKafkaMessageDTO dto) {
        log.info("Notifying passenger that driver {} has arrived for trip {}", tripTracker.getPairedDriverId(), tripTracker.getTripId());

        TripEventsKafkaMessageDTO socketMetadata = tripTracker.getSocketMetadata();

        List<TripEventsKafkaMessageDTO.RouteNameDTO> routeNameDTOS = socketMetadata.getRoutesName();
        TripEventsKafkaMessageDTO tripEvent = TripEventsKafkaMessageDTO.builder()
                .tripId(tripTracker.getTripId())
                .tripRequestId(tripTracker.getTripRequestId())
                .tripSearchId(tripTracker.getTripSearchId())
                .userId(tripTracker.getUserId())
                .driverId(tripTracker.getPairedDriverId())
                .tripStatus(status)
                .finalAgreedFare(tripTracker.getFare().getFinalAgreedFare())
                .stoppageOrder(socketMetadata.getStoppageOrder())
                .nextStop(getStatusWiseStop(tripTracker, etaWithPolyline))
                .routesName(routeNameDTOS)
                .assignedVehicle(VehicleDTO.builder()
                        .serviceType(tripTracker.getService().getServiceType())
                        .serviceOption(tripTracker.getService().getServiceOption())
                        .name(tripTracker.getVehicleName())
                        .brand(tripTracker.getVehicleBrand())
                        .model(tripTracker.getVehicleModel())
                        .color(tripTracker.getVehicleColor())
                        .year(tripTracker.getVehicleYear())
                        .numberPlate(tripTracker.getNumberPlate())
                        .build())
                .eta(eta)
                .etaWithPolyline(etaWithPolyline)
                .locations(socketMetadata.getLocations())
                .userInfo(socketMetadata.getUserInfo())
                .driverInfo(socketMetadata.getDriverInfo())
                .newFare(socketMetadata.getNewFare())
                .build();
        BeanUtils.copyProperties(tripEvent, dto);

        TripTracker updatedTripTracker = tripTrackerRepository.findByTripId(tripTracker.getTripId());

        if (isEtaProcessable(updatedTripTracker.getStatus())) {
            tripEventsPublisher.publishForEtaUpdate(updatedTripTracker.getTripId(), dto);
        } else {
            log.info("Not publishing trip event for trip {} as it is not in a state where ETA can be calculated", tripTracker.getTripId());
        }

    }

    private Integer getStatusWiseStop(TripTracker tripTracker, EtaWithPolylineResponseDTO etaResp) {
        if(tripTracker.getStatus() == TripStatus.GO_TO_PICKUP)
        {
            return null;
        }
        else if (tripTracker.getStatus()  == TripStatus.START)
        {
            if (etaResp.getRoutes() != null && !etaResp.getRoutes().isEmpty() && etaResp.getRoutes().size() > 1) {
                return  1;
            }
        }
        else if (tripTracker.getStatus()  == TripStatus.STOPPAGE)
        {
            Integer maxStoppageOrder = getMaxStoppageOrder(tripTracker);
            return tripTracker.getStoppageOrder() < maxStoppageOrder
                            ? tripTracker.getStoppageOrder() + 1
                            : null;
        }
        return null;
    }


    private TripEventsKafkaMessageDTO.ETA mapEta(
            TripEtaState state
    ) {


        TripEtaState.RouteSegment currentSegment =
                state.getSegments().get(state.getCurrentSegmentIndex());

        double etaMinutes =
                currentSegment.getRemainingEta();

        double distanceKm =
                currentSegment.getRemainingDistance();

        return TripEventsKafkaMessageDTO.ETA.builder()
                .timeUnit("minute")
                .distanceUnit("km")

                // Pickup ETA (only before START)
                .pickUpEta(
                        state.getTripStatus() == TripStatus.GO_TO_PICKUP
                                ? currentSegment.getRemainingEta()
                                : null
                )
                .pickUpDistance(
                        state.getTripStatus() == TripStatus.GO_TO_PICKUP
                                ? currentSegment.getRemainingDistance()
                                : null
                )

                // Drop ETA (always relevant)
                .dropOffEta(
                        state.getTripStatus() != TripStatus.GO_TO_PICKUP
                                ? etaMinutes
                                : null)
                .dropOffDistance(
                        state.getTripStatus() != TripStatus.GO_TO_PICKUP
                                ? distanceKm
                                : null)

                .build();
    }

    private EtaWithPolylineResponseDTO mapEtaWithPolyline(
            TripEtaState state
    ) {

        List<EtaWithPolylineResponseDTO.Route> routes =
                state.getSegments()
                        .stream()
                        .filter(s -> !s.isCompleted())
                        .map(segment -> EtaWithPolylineResponseDTO.Route.builder()
                                .waypointOrder(segment.getOrder())
                                .distance(segment.getRemainingDistance()) // KM
                                .duration(segment.getRemainingEta())       // MIN
                                .endLocation(
                                        EtaWithPolylineResponseDTO.Location.builder()
                                                .latitude(segment.getEndLat())
                                                .longitude(segment.getEndLng())
                                                .build()
                                )
                                .build()
                        )
                        .toList();

        return EtaWithPolylineResponseDTO.builder()
                .timeUnit("minute")
                .distanceUnit("km")
                .duration(
                        routes.stream()
                                .mapToDouble(EtaWithPolylineResponseDTO.Route::getDuration)
                                .sum()
                )
                .distance(
                        routes.stream()
                                .mapToDouble(EtaWithPolylineResponseDTO.Route::getDistance)
                                .sum()
                )
                .routes(routes)
                .build();
    }

    private double safeEta(double eta) {
        if (Double.isNaN(eta) || Double.isInfinite(eta)) {
            return 0.0;
        }
        return Math.max(0.0, eta);
    }


}
