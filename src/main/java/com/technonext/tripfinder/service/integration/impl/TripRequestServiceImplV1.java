//package com.technonext.tripfinder.service.impl;
//
//import com.nimbusds.jose.util.Pair;
//import com.technonext.tripfinder.cache.service.BiddingResponseCache;
//import com.technonext.tripfinder.cache.service.TripParticipantStatusCache;
//import com.technonext.tripfinder.enam.*;
//import com.technonext.tripfinder.exception.BusinessValidationException;
//import com.technonext.tripfinder.mapper.*;
//import com.technonext.tripfinder.model.dto.LatLng;
//import com.technonext.tripfinder.model.dto.request.*;
//import com.technonext.tripfinder.model.dto.response.*;
//import com.technonext.tripfinder.model.entity.DriverLocation;
//import com.technonext.tripfinder.model.entity.TripRequest;
//import com.technonext.tripfinder.model.entity.TripResponse;
//import com.technonext.tripfinder.model.entity.TripTracker;
//import com.technonext.tripfinder.publishers.impl.TripEventsPublisherImpl;
//import com.technonext.tripfinder.repository.TripRequestRepository;
//import com.technonext.tripfinder.repository.TripResponseRepository;
//import com.technonext.tripfinder.repository.TripTrackerRepository;
//import com.technonext.tripfinder.security.util.SecurityUtils;
//import com.technonext.tripfinder.service.*;
//import jakarta.transaction.Transactional;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.BeanUtils;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.ApplicationContext;
//import org.springframework.scheduling.annotation.Async;
//import org.springframework.stereotype.Service;
//
//import java.time.Instant;
//import java.util.*;
//import java.util.stream.Collectors;
//
//import static com.technonext.tripfinder.constants.Constant.DRIVER;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class TripRequestServiceImplV1 implements TripRequestServiceV1 {
//
//    private final NearbyParticipantService nearbyParticipantService;
//    private final EtaService etaService;
//    private final PriorityEngineService priorityEngineService;
//    private final BiddingService biddingService;
//    private final TripParticipantStatusCache tripParticipantStatusCache;
//    private final BiddingResponseCache biddingResponseCache;
//    private final DriverService driverService;
//    private final UserService userService;
//    private final ApplicationContext context;
//    private final TripRequestRepository tripRequestRepository;
//    private final TripResponseRepository tripResponseRepository;
//    private final TripEventsPublisherImpl tripEventsPublisher;
//    private final TripTrackerRepository tripTrackerRepository;
//    private final MapService mapService;
//
//    @Value("${tripfinder.service.calculate-on-type-only}")
//    private boolean calculateOnTypeOnly;
//
//    private final String CLASS_NAME = this.getClass().getSimpleName();
//
//    @Override
//    public TripResponseDTO tripRequestProcess(TripRequestDTO tripRequest, String token) {
//        final String method = "tripRequestProcess";
//        String userId = SecurityUtils.getCurrentUserId();
//        tripRequest.setUserId(userId);
//        log.info("{}::{} - Trip request started. clientTripRequestId={}, userId={}", CLASS_NAME, method, tripRequest.getClientTripRequestId(), userId);
//
//        try {
//            UserDetailsResponse user = getUserInfoByUserId(userId);
//
//            int currentRadius = 1;
//            List<ParticipantResponseDTO> driverListFromLocation = fetchAndFilterDrivers(tripRequest, currentRadius, token);
//
//            List<DriverInfoResponseDTO> driverInfo = fetchDriverInfo(
//                    driverListFromLocation.stream().map(ParticipantResponseDTO::getParticipantId).toList(), token);
//
//            Pair<EtaResponseDTO, EtaResponseDTO> etaPair = fetchEta(tripRequest, driverListFromLocation);
//            DpeResponseDTO prioritized = prioritizeDrivers(tripRequest, driverListFromLocation, etaPair.getLeft(), driverInfo);
//
//            saveTripRequest(tripRequest, driverListFromLocation, driverInfo);
//
//            BiddingResponseDTO bidding = getBiddingResponse(tripRequest, prioritized, driverInfo,
//                    etaPair.getLeft(), etaPair.getRight(), driverListFromLocation, user);
//
//            context.getBean(TripRequestServiceImplV1.class).tripFindingAsync(tripRequest, bidding.getSessionId(), token);
//
//            TripResponseDTO response = new TripResponseDTO();
//            BeanUtils.copyProperties(bidding, response);
//            saveTripResponse(response, tripRequest.getClientTripRequestId());
//
//            log.info("{}::{} - Trip request end. clientTripRequestId={}, userId={}", CLASS_NAME, method, tripRequest.getClientTripRequestId(), userId);
//            return response;
//
//        } catch (Exception e) {
//            log.error("Error in tripRequestProcess for requestId={}, userId={}, message={}",
//                    tripRequest.getClientTripRequestId(), userId, e.getMessage(), e);
//            throw e;
//        }
//    }
//
//    @Async("taskExecutor")
//    public void tripFindingAsync(TripRequestDTO tripRequest, String sessionId, String token) {
//        log.info("TripFindingAsync started in thread: {}", Thread.currentThread().getName());
//
//        String tripRequestId = tripRequest.getClientTripRequestId();
//        String userId = tripRequest.getUserId();
//        int currentRadius = 1;
//        int maxRadius = 5;
//
//        try {
//            boolean tripCancel = false;
//            boolean isPairedUser = false;
//
//            while (!tripCancel && !isPairedUser && currentRadius <= maxRadius) {
//                if (checkCancelAndPaired(tripRequestId, userId)) break;
//
//                List<ParticipantResponseDTO> currentBatch = fetchAndFilterDrivers(tripRequest, currentRadius, token);
//                if (currentBatch.isEmpty()) {
//                    log.warn("No drivers found for tripId={}, radius={}", tripRequestId, currentRadius);
//                    currentRadius++;
//                    continue;
//                }
//
//                List<String> driverIds = currentBatch.stream().map(ParticipantResponseDTO::getParticipantId).toList();
//                List<DriverInfoResponseDTO> driverInfo = fetchDriverInfo(driverIds, token);
//
//                addOrUpdateDriverLocations(tripRequestId, currentBatch, driverInfo);
//
//                Pair<EtaResponseDTO, EtaResponseDTO> etaPair = fetchEta(tripRequest, currentBatch);
//
//                if (checkCancelAndPaired(tripRequestId, userId)) break;
//
//                currentBatch = filterPermanentBlocked(tripRequestId, currentBatch);
//
//                DpeResponseDTO prioritized = prioritizeDrivers(tripRequest, currentBatch, etaPair.getLeft(), driverInfo);
//
//                currentBatch = currentBatch.stream()
//                        .filter(p -> prioritized.getAllowedDrivers().stream()
//                                .anyMatch(d -> d.getDriverId().equals(p.getParticipantId())))
//                        .collect(Collectors.toList());
//
//                addDriverToBidding(driverInfo, prioritized, currentBatch, etaPair.getLeft(), etaPair.getRight(), sessionId);
//
//                currentRadius++;
//                tripCancel = isTripCancelled(tripRequestId);
//                isPairedUser = isPairedUser(tripRequestId, userId);
//            }
//
//        } catch (Exception e) {
//            log.error("Fatal error in tripFindingAsync for tripId={}, message={}", tripRequestId, e.getMessage(), e);
//        } finally {
//            log.info("End of TripFindingAsync for tripId={} in thread={}", tripRequestId, Thread.currentThread().getName());
//        }
//    }
//
//    private List<ParticipantResponseDTO> fetchAndFilterDrivers(TripRequestDTO tripRequest, int radius, String token) {
//        List<ParticipantResponseDTO> drivers = getDriverListFromLocationService(tripRequest, radius, token);
//        if (drivers != null) {
//            drivers = drivers.stream()
//                    .filter(d -> !tripParticipantStatusCache.isPairedDriver(d.getParticipantId()))
//                    .toList();
//        }
//        return drivers;
//    }
//
//    private List<DriverInfoResponseDTO> fetchDriverInfo(List<String> driverIds, String token) {
//        if (driverIds == null || driverIds.isEmpty()) return Collections.emptyList();
//        PaginatedResponse<DriverInfoResponseDTO> infos = driverService.getDriversDetails(
//                DriverDetailsListRequest.builder()
//                        .driverIds(driverIds)
//                        .page(0)
//                        .size(50)
//                        .includeAssignedVehicle(true)
//                        .build(), token);
//        return infos.getContent();
////        List<DriverInfoResponseDTO> allDrivers = driverService.getAllDriverInfo();
////        return allDrivers.stream()
////                .filter(d -> driverIds.contains(d.getDriverId()))
////                .toList();
//    }
//
//    private Pair<EtaResponseDTO, EtaResponseDTO> fetchEta(TripRequestDTO tripRequest, List<ParticipantResponseDTO> drivers) {
//        EtaResponseDTO eta = getEtaFromEtaService(tripRequest, drivers);
//        EtaResponseDTO dropEta = getDropOffEtaFromEtaService(tripRequest, drivers);
//        return Pair.of(eta, dropEta);
//    }
//
//    private List<ParticipantResponseDTO> filterPermanentBlocked(String tripRequestId, List<ParticipantResponseDTO> drivers) {
//        Set<String> blocked = tripParticipantStatusCache.getDriverPermanentBlockByTripRequestId(tripRequestId);
//        if (blocked != null && !blocked.isEmpty()) {
//            int before = drivers.size();
//            drivers = drivers.stream()
//                    .filter(d -> !blocked.contains(d.getParticipantId()))
//                    .collect(Collectors.toList());
//            log.info("Filtered {} blocked drivers for trip={}", before - drivers.size(), tripRequestId);
//        }
//        return drivers;
//    }
//
//    private DpeResponseDTO prioritizeDrivers(TripRequestDTO tripRequest,
//                                             List<ParticipantResponseDTO> drivers,
//                                             EtaResponseDTO eta,
//                                             List<DriverInfoResponseDTO> driverInfo) {
//        DpeResponseDTO prioritized = getPrioritizedDriverList(tripRequest, drivers, eta, driverInfo);
//        managePermanentBlock(prioritized);
//        return prioritized;
//    }
//
//    public Boolean checkCancelAndPaired(String tripRequestId, String userId){
//        boolean tripCancel = isTripCancelled(tripRequestId);
//        boolean isPairedUser = isPairedUser(tripRequestId, userId);
//        if (tripCancel) {
//            log.info("Trip {} cancelled by user. Stopping process.", tripRequestId);
//            return true;
//        }
//        if (isPairedUser) {
//            log.info("User {} is already paired for trip {}. Stopping process.", userId, tripRequestId);
//            return true;
//        }
//        return false;
//    }
//
//    public void managePermanentBlock(DpeResponseDTO prioritized){
//        if(prioritized != null && prioritized.getRejectedDrivers() != null && !prioritized.getRejectedDrivers().isEmpty()) {
//            List<String> rejectedParticipantIds = prioritized.getRejectedDrivers().stream()
//                    .map(DpeResponseDTO.DriverResult::getDriverId)
//                    .toList();
//            tripParticipantStatusCache.addPermanentBlockByTripRequestId(prioritized.getClientTripRequestId(), rejectedParticipantIds);
//        }
//    }
//
//    public void addDriverToBidding(List<DriverInfoResponseDTO> driverInfo,
//                                   DpeResponseDTO prioritized,
//                                   List<ParticipantResponseDTO> currentBatch,
//                                   EtaResponseDTO eta,
//                                   EtaResponseDTO dropOffEta,
//                                   String sessionId) {
//
//        List<String> prioritizedParticipantIds = extractPrioritizedParticipantIds(prioritized);
//        Map<String, ParticipantResponseDTO> participantMap = buildParticipantMap(currentBatch);
//        Map<String, EtaResponseDTO.PickUpEta> etaMap = buildEtaMap(eta);
//        Map<String, EtaResponseDTO.PickUpEta> dropOffEtaMap = buildEtaMap(dropOffEta);
//
//        List<BiddingDriverDTO> drivers = buildBiddingDrivers(driverInfo, prioritizedParticipantIds, participantMap, etaMap, dropOffEtaMap);
//
//        biddingService.addDriverToBiddingSession(sessionId, drivers);
//    }
//
//    public BiddingResponseDTO getBiddingResponse(TripRequestDTO tripRequest,
//                                                 DpeResponseDTO prioritized,
//                                                 List<DriverInfoResponseDTO> driverInfo,
//                                                 EtaResponseDTO eta,
//                                                 EtaResponseDTO dropOffEta,
//                                                 List<ParticipantResponseDTO> currentBatch,
//                                                 UserDetailsResponse user) {
//
//        List<String> prioritizedParticipantIds = extractPrioritizedParticipantIds(prioritized);
//        Map<String, ParticipantResponseDTO> participantMap = buildParticipantMap(currentBatch);
//        Map<String, EtaResponseDTO.PickUpEta> etaMap = buildEtaMap(eta);
//        Map<String, EtaResponseDTO.PickUpEta> dropOffEtaMap = buildEtaMap(dropOffEta);
//
//        List<BiddingDriverDTO> drivers = buildBiddingDrivers(driverInfo, prioritizedParticipantIds, participantMap, etaMap, dropOffEtaMap);
//
//        BiddingRequestDTO biddingRequestDTO = BiddingRequestDtoConverter.toDto(tripRequest, user, drivers);
//
//        BiddingResponseDTO bidding = biddingService.createBiddingSession(biddingRequestDTO);
//        biddingResponseCache.saveBiddingResponse(tripRequest.getClientTripRequestId(), bidding);
//
//        return bidding;
//    }
//
//
//    private List<String> extractPrioritizedParticipantIds(DpeResponseDTO prioritized) {
//        return prioritized != null && prioritized.getAllowedDrivers() != null
//                ? prioritized.getAllowedDrivers().stream()
//                .map(DpeResponseDTO.DriverResult::getDriverId)
//                .toList()
//                : new ArrayList<>();
//    }
//
//    private Map<String, ParticipantResponseDTO> buildParticipantMap(List<ParticipantResponseDTO> participants) {
//        return participants.stream()
//                .collect(Collectors.toMap(ParticipantResponseDTO::getParticipantId, p -> p));
//    }
//
//    private Map<String, EtaResponseDTO.PickUpEta> buildEtaMap(EtaResponseDTO eta) {
//        if (eta == null || eta.getPickUpEtas() == null) return Map.of();
//        return eta.getPickUpEtas().stream()
//                .collect(Collectors.toMap(
//                        EtaResponseDTO.PickUpEta::getParticipantId,
//                        e -> e,
//                        (oldValue, newValue) -> oldValue
//                ));
//    }
//
//    private List<BiddingDriverDTO> buildBiddingDrivers(List<DriverInfoResponseDTO> driverInfo,
//                                                       List<String> prioritizedParticipantIds,
//                                                       Map<String, ParticipantResponseDTO> participantMap,
//                                                       Map<String, EtaResponseDTO.PickUpEta> etaMap,
//                                                       Map<String, EtaResponseDTO.PickUpEta> dropOffEtaMap) {
//
//        return driverInfo.stream()
//                .filter(d -> prioritizedParticipantIds.contains(d.getDriverId()))
//                .map(d -> {
//                    ParticipantResponseDTO participant = participantMap.get(d.getDriverId());
//                    EtaResponseDTO.PickUpEta driverEta = etaMap.get(d.getDriverId());
//                    EtaResponseDTO.PickUpEta dropEta = dropOffEtaMap.get(d.getDriverId());
//                    return BiddingDriverDtoConverter.toDto(d, participant, driverEta, dropEta);
//                }).toList();
//    }
//
//    public DpeResponseDTO getPrioritizedDriverList(TripRequestDTO tripRequest , List<ParticipantResponseDTO>  currentBatch ,EtaResponseDTO eta ,List<DriverInfoResponseDTO> driverInfo){
//        DpeRequestDTO dpeRequestDTO = DpeRequestDTO.builder()
//                .userId(tripRequest.getUserId())
//                .clientTripRequestId(tripRequest.getClientTripRequestId())
//                .tripSearchId(tripRequest.getTripSearchId())
//                .pickup(new LatLng(tripRequest.getPickup().getLatitude(), tripRequest.getPickup().getLongitude()))
//                .preferences(tripRequest.getPreferences())
//                .drivers(currentBatch.stream().map(p -> {
//
//                    EtaResponseDTO.PickUpEta etaForDriver = eta.getPickUpEtas().stream()
//                            .filter(e -> e.getParticipantId().equals(p.getParticipantId()))
//                            .findFirst()
//                            .orElse(EtaResponseDTO.PickUpEta.builder().build());
//                    DriverInfoResponseDTO info = driverInfo.stream()
//                            .filter(d -> d.getDriverId().equals(p.getParticipantId()))
//                            .findFirst()
//                            .orElse(DriverInfoResponseDTO.builder().build());
//                    return DpeRequestDTO.Driver.builder()
//                            .driverId(info.getDriverId())
//                            .driverRating(info.getRating() != null ? info.getRating() : 0.0)
//                            .assignedVehicle(info.getAssignedVehicle())
//                            .preferredDestinations(info.getPreferredDestinations())
//                            .driverDistanceToPickUp(etaForDriver.getDriverDistanceToPickUp())
//                            .driverTimeToPickUp(etaForDriver.getDriverTimeToPickUp())
//                            .build();
//                }).toList())
//                .build();
//        //return priorityEngineService.prioritizeParticipantsV2(dpeRequestDTO);
//        return priorityEngineService.rankDrivers(dpeRequestDTO);
//    }
//    public EtaResponseDTO getEtaFromEtaService(TripRequestDTO tripRequest , List<ParticipantResponseDTO>  currentBatch){
//        List<EtaRequestDTO.Location> source = currentBatch.stream().map(p -> EtaRequestDTO.Location.builder()
//                .participantId(p.getParticipantId())
//                .latitude(p.getLocation().getLatitude())
//                .longitude(p.getLocation().getLongitude())
//                .build()).toList();
//        EtaRequestDTO etaRequestDTO = EtaRequestDTO.builder()
//                .service(tripRequest.getTripDetails().getService())
//                .destination(EtaRequestDTO.Location.builder()
//                        .participantId(tripRequest.getUserId())
//                        .latitude(tripRequest.getPickup().getLatitude())
//                        .longitude(tripRequest.getPickup().getLongitude())
//                        .build())
//                .sources(source)
//                .build();
//        //EtaResponseDTO eta = etaService.getDummyEtaResponse(etaRequestDTO);
//        return etaService.calculateRequestEta(etaRequestDTO);
//    }
//
//    public EtaResponseDTO getDropOffEtaFromEtaService(TripRequestDTO tripRequest , List<ParticipantResponseDTO>  currentBatch){
//        List<EtaRequestDTO.Location> source = currentBatch.stream().map(p -> EtaRequestDTO.Location.builder()
//                .participantId(p.getParticipantId())
//                .latitude(tripRequest.getPickup().getLatitude())
//                .longitude(tripRequest.getPickup().getLongitude())
//                .build()).toList();
//        EtaRequestDTO etaRequestDTO = EtaRequestDTO.builder()
//                .service(tripRequest.getTripDetails().getService())
//                .destination(EtaRequestDTO.Location.builder()
//                        .participantId(tripRequest.getUserId())
//                        .latitude(tripRequest.getDrop().getLatitude())
//                        .longitude(tripRequest.getDrop().getLongitude())
//                        .build())
//                .sources(source)
//                .build();
//        //EtaResponseDTO eta = etaService.getDummyEtaResponse(etaRequestDTO);
//        return etaService.calculateRequestEta(etaRequestDTO);
//    }
//
//    public UserDetailsResponse getUserInfoByUserId(String userId){
//        return userService.getUserDetails(Map.of("userId", userId));
//    }
//
//    public List<ParticipantResponseDTO> getDriverListFromLocationService(TripRequestDTO tripRequest , Integer currentRadius , String token){
//        ServiceOption serviceOption = tripRequest.getTripDetails().getService().getServiceOption();
//        if(calculateOnTypeOnly){
//            log.info("Calculate on type only is enabled. Skipping service option for get driver list.");
//            serviceOption = null;
//        }
//        NearbyParticipantRequestDTO nearbyRequest = NearbyParticipantRequestDTO.builder()
//                .source(DRIVER)
//                .latitude(tripRequest.getPickup().getLatitude())
//                .longitude(tripRequest.getPickup().getLongitude())
//                .serviceType(tripRequest.getTripDetails().getService().getServiceType())
//                .serviceOption(serviceOption)
//                .eventType(EventType.ONLINE)
//                .radius(currentRadius)
//                .build();
//        List<ParticipantResponseDTO> found = null;
//        try {
//            //found = nearbyParticipantService.findNearbyServices(nearbyRequest, 1); //DUMMY
//            found = nearbyParticipantService.findNearbyDrivers(nearbyRequest, token).getData();
//        }catch (Exception e){
//            log.error("Error in location service call for tripId={}, message={}", tripRequest.getClientTripRequestId(), e.getMessage(), e);
//            throw new BusinessValidationException("Failed to fetch nearby drivers: " + e.getMessage());
//        }
//        return found;
//    }
//
//    @Transactional
//    public void addOrUpdateDriverLocations(String tripRequestId, List<ParticipantResponseDTO> currentBatch, List<DriverInfoResponseDTO> driverInfo ) {
//
//        Map<String, DriverInfoResponseDTO> driverInfoMap = driverInfo.stream()
//                .collect(Collectors.toMap(DriverInfoResponseDTO::getDriverId, d -> d));
//        TripRequest tripRequest = tripRequestRepository.findByClientTripRequestId(tripRequestId);
//        if (tripRequest == null) {
//            throw new RuntimeException("TripRequest not found for ID: " + tripRequestId);
//        }
//
//        List<DriverLocation> existingLocations = tripRequest.getDriversLocation();
//        if (existingLocations == null) {
//            existingLocations = new ArrayList<>();
//            tripRequest.setDriversLocation(existingLocations);
//        }
//        List<DriverLocation> newLocations = currentBatch.stream()
//                .map(p -> DriverLocation.builder()
//                        .driverId(p.getParticipantId())
//                        .latitude(p.getLocation().getLatitude())
//                        .longitude(p.getLocation().getLongitude())
//                        .tripRequest(tripRequest)
//                        .assignedVehicle(DriverLocation.VehicleDTO.builder()
//                                .serviceType(driverInfoMap.get(p.getParticipantId()).getAssignedVehicle().getServiceType())
//                                .serviceOption(driverInfoMap.get(p.getParticipantId()).getAssignedVehicle().getServiceOption())
//                                .vehicleName(driverInfoMap.get(p.getParticipantId()).getAssignedVehicle().getName())
//                                .vehicleModel(driverInfoMap.get(p.getParticipantId()).getAssignedVehicle().getModel())
//                                .vehicleBrand(driverInfoMap.get(p.getParticipantId()).getAssignedVehicle().getBrand())
//                                .vehicleYear(driverInfoMap.get(p.getParticipantId()).getAssignedVehicle().getYear())
//                                .vehicleColor(driverInfoMap.get(p.getParticipantId()).getAssignedVehicle().getColor())
//                                .numberPlate(driverInfoMap.get(p.getParticipantId()).getAssignedVehicle().getNumberPlate())
//                                .build())
//                        .build())
//                .toList();
//
//        for (DriverLocation newLocation : newLocations) {
//            Optional<DriverLocation> existing = existingLocations.stream()
//                    .filter(d -> d.getDriverId().equals(newLocation.getDriverId()))
//                    .findFirst();
//
//            if (existing.isPresent()) {
//                DriverLocation current = existing.get();
//                current.setLatitude(newLocation.getLatitude());
//                current.setLongitude(newLocation.getLongitude());
//            } else {
//                newLocation.setTripRequest(tripRequest);
//                existingLocations.add(newLocation);
//            }
//        }
//        tripRequestRepository.save(tripRequest); // Cascade updates automatically
//    }
//
//    @Override
//    public void handleParticipantResponse(ParticipantStatusRequestDTO request) {
//
//        final String method = "tripRequestProcess";
//        String userId = request.getParticipantId();
//        log.info("{}::{} - Start handle Participant Response TripRequestId={}, userId={}", CLASS_NAME, method, request.getTripRequestId(), userId);
//
//        String participantType = request.getParticipantType();
//        String status = request.getStatus();
//        String participantId = request.getParticipantId();
//        String tripRequestId = request.getTripRequestId();
//
//        if (!ParticipantStatus.ACCEPT.name().equalsIgnoreCase(status) && !ParticipantStatus.DECLINE.name().equalsIgnoreCase(status) && !ParticipantStatus.TIMEOUT.name().equalsIgnoreCase(status)) {
//            throw new BusinessValidationException("Invalid status. Must be 'accept','decline' or 'timeout'.");
//        }
//
//        // Only handle driver for now
//        if ("driver".equalsIgnoreCase(participantType)) {
//            if (ParticipantStatus.ACCEPT.name().equalsIgnoreCase(status)) {
//                tripParticipantStatusCache.addAcceptedDriverByTripRequestId(tripRequestId, participantId);
//            }else if(ParticipantStatus.DECLINE.name().equalsIgnoreCase(status)) {
//                tripParticipantStatusCache.addDeclinedWithCount(tripRequestId, participantId);
//            }else if(ParticipantStatus.TIMEOUT.name().equalsIgnoreCase(status)) {
//                tripParticipantStatusCache.addTimeoutListByTripRequestId(tripRequestId, participantId);
//            }
//        }
//
//        if ("user".equalsIgnoreCase(participantType)) {
//            if(request.getAcceptedDriverId() == null || request.getAcceptedDriverId().isEmpty()){
//                throw new BusinessValidationException("Accepted driver id is required for user accept action.");
//            }
//            if (ParticipantStatus.ACCEPT.name().equalsIgnoreCase(status)) {
//                String driverId = request.getAcceptedDriverId();
//                Boolean isPaired = tripParticipantStatusCache.isPairedDriver(driverId);
//                if (isPaired != null && isPaired) {
//                    throw new BusinessValidationException("Driver already paired with another user.");
//                }
//                cashDataForTripRequestAcceptByUser(tripRequestId, participantId, driverId);
//            }
//            // User and driver both accepted
//            String driver = tripParticipantStatusCache.getPairedDriverByTripRequestId(tripRequestId);
//            if(driver != null && !driver.isEmpty()){
//                log.info("User {} paired with driver {} for trip {}", participantId, driver, tripRequestId);
//            }
//            saveToDbAndNotifyWebSocket(tripRequestId, participantId, request.getAcceptedDriverId());
//        }
//        log.info("{}::{} - End handle Participant Response TripRequestId={}, userId={}", CLASS_NAME, method, request.getTripRequestId(), userId);
//    }
//
//    @Transactional
//    public void saveToDbAndNotifyWebSocket(String tripRequestId, String participantId, String driverId){
//
//        TripRequest tripRequest = tripRequestRepository.findByClientTripRequestId(tripRequestId);
//        ScheduleType scheduleType = tripRequest.getService().getScheduleType();
//        String tripId = UUID.randomUUID().toString();
//        TripEventsKafkaMessageDTO dto = TripEventsKafkaMessageDTO.builder()
//                .tripId(tripId) //TODO: need to map with real data
//                .tripRequestId(tripRequestId)
//                .userId(participantId)
//                .driverId(driverId)
//                .build();
//
//        DriverLocation driverLocation = tripRequest.getDriversLocation().stream()
//                .filter(d -> d.getDriverId().equalsIgnoreCase(driverId))
//                .findFirst()
//                .orElse(null);
//
//        if(scheduleType == ScheduleType.ON_DEMAND){
//            dto.setTripStatus(TripStatus.GO_TO_PICKUP);
//
//            PolylineRequestDTO polylineRequestDTO = new PolylineRequestDTO();
//            tripRequest.getLocations().forEach(l -> {
//                PolylineRequestDTO.Location origin = new PolylineRequestDTO.Location();
//                origin.setLatitude(driverLocation.getLatitude());
//                origin.setLongitude(driverLocation.getLongitude());
//                polylineRequestDTO.setOrigin(origin);
//                if(l.getLocationType().name().equalsIgnoreCase(LocationType.PICKUP.name())){
//                    PolylineRequestDTO.Location location = new PolylineRequestDTO.Location();
//                    location.setLatitude(l.getLatitude());
//                    location.setLongitude(l.getLongitude());
//                    polylineRequestDTO.setDestination(location);
//                }
//            });
//
//            ServiceDetailsSearchDTO service = new ServiceDetailsSearchDTO();
//            BeanUtils.copyProperties(tripRequest.getService(), service);
//            EtaWithPolylineRequestDTO etaWithPolylineRequestDTO = EtaWithPolylineRequestConverter.toDto(polylineRequestDTO , service);
//
//            EtaWithPolylineResponseDTO pickupEtaAndPolylinePickup =  etaService.calculateEtaWithPolyline(etaWithPolylineRequestDTO);
//            TripEventsKafkaMessageDTO.ETA eta = TripEventsKafkaMessageDTO.ETA.builder()
//                    .timeUnit(pickupEtaAndPolylinePickup.getTimeUnit())
//                    .distanceUnit(pickupEtaAndPolylinePickup.getDistanceUnit())
//                    .pickUpEta(pickupEtaAndPolylinePickup.getEta())
//                    .pickUpDistance(pickupEtaAndPolylinePickup.getDistance())
//                    .build();
//
////            PolylineRequestDTO polylineRequestForDrop = new PolylineRequestDTO();
////            tripRequest.getLocations().forEach(l -> {
////                if(l.getLocationType().name().equalsIgnoreCase(LocationType.PICKUP.name())){
////                    PolylineRequestDTO.Location originForDrop = new PolylineRequestDTO.Location();
////                    originForDrop.setLatitude(l.getLatitude());
////                    originForDrop.setLongitude(l.getLongitude());
////                    polylineRequestForDrop.setOrigin(originForDrop);
////                }
////                if(l.getLocationType().name().equalsIgnoreCase(LocationType.DROP.name())){
////                    PolylineRequestDTO.Location location = new PolylineRequestDTO.Location();
////                    location.setLatitude(l.getLatitude());
////                    location.setLongitude(l.getLongitude());
////                    polylineRequestForDrop.setDestination(location);
////                }
////            });
////
////            EtaWithPolylineRequestDTO etaWithPolylineRequestForDrop = new EtaWithPolylineRequestDTO();
////            BeanUtils.copyProperties(polylineRequestForDrop, etaWithPolylineRequestForDrop);
////            etaWithPolylineRequestForDrop.setService(service);
////
////            EtaWithPolylineResponseDTO pickupEtaAndPolylineForDrop =  etaService.calculateEtaWithPolyline(etaWithPolylineRequestForDrop);
////            eta.setDropOffEta(pickupEtaAndPolylineForDrop.getEta());
////            eta.setDropOffDistance(pickupEtaAndPolylineForDrop.getDistance());
//            //TODO: update driver to pickup eta in DB
//            dto.setEta(eta);
//            dto.setPolyline(pickupEtaAndPolylinePickup.getPolyline());
//
//        }else if(scheduleType == ScheduleType.SCHEDULED){
//            dto.setTripStatus(TripStatus.PAIRED);
//        }
//        saveTripTrack(tripRequestId, participantId, driverId, tripId, tripRequest , dto.getTripStatus(), scheduleType, driverLocation, dto);
//        tripEventsPublisher.publish(tripId, dto);
//    }
//
//    public void saveTripTrack(String tripRequestId, String participantId, String driverId, String tripId, TripRequest tripRequest, TripStatus status, ScheduleType scheduleType, DriverLocation driverLocation,  TripEventsKafkaMessageDTO dto){
//        TripTracker tripTracker = TripTrackerConverter.toEntity(tripRequestId, participantId, driverId, tripId, tripRequest, status, driverLocation);
//        tripTracker.setPairedAt( DateTimeUtils.createInstantNow());
//        tripTracker.setSocketMetadata(dto);
//        if(scheduleType == ScheduleType.ON_DEMAND){
//            tripTracker.setGotoPickUpAt( DateTimeUtils.createInstantNow());
//        }
//        tripTrackerRepository.save(tripTracker);
//    }
//
//    void cashDataForTripRequestAcceptByUser(String tripRequestId, String participantId, String driverId){
//        tripParticipantStatusCache.addTripRequestIdByPairedDriver(tripRequestId, driverId);
//        tripParticipantStatusCache.addPairedDriverByTripRequestId(tripRequestId, driverId);
//        tripParticipantStatusCache.addPairedUserByTripRequestId(tripRequestId, participantId);
//        tripParticipantStatusCache.addPairedUserByDriverId(driverId, participantId);
//        tripParticipantStatusCache.addTripRequestIdByPairedUser(tripRequestId, participantId);
//    }
//
//    @Override
//    @Transactional
//    public void cancelTrip(TripRequestCancelRequestDTO request) {
//        String tripRequestId = request.getTripRequestId().toString();
//        String userId = request.getUserId();
//        if (tripParticipantStatusCache.isTripCancelled(request.getTripRequestId().toString())) {
//            throw new BusinessValidationException("Trip already cancelled.");
//        }
//        tripParticipantStatusCache.setTripCancelled(request.getTripRequestId().toString());
//        tripParticipantStatusCache.removeTripRequestIdByPairedUser(userId);
//        tripParticipantStatusCache.clearAll(request.getTripRequestId().toString());
//        notifyToBiddingService(tripRequestId, request.getSessionId(), userId, request.getReason() != null ? request.getReason() : "");
//
//        TripRequest tripRequest = tripRequestRepository.findByClientTripRequestId(tripRequestId);
//        if(tripRequest != null) {
//            tripRequest.setStatus(TripRequestStatus.CANCELLED);
//            tripRequestRepository.save(tripRequest);
//        }
//    }
//
//    public void notifyToBiddingService(String tripRequestId,String sessionId, String userId, String reason){
////        TripRequestCancelKafkaMessageDTO event = TripRequestCancelKafkaMessageDTO.builder()
//////                .tripRequestId(tripRequestId)
//////                .userId(userId)
////                .cancelledBy(userId)
////                .reason(reason)
////                .build();
////        TripRequestCancelPublisher.publish(userId, event);
//       BiddingCancelResponseDTO biddingCancelResponseDTO = biddingService.cancelBiddingSession(sessionId, userId, reason);
//    }
//
//    public boolean isTripCancelled(String tripRequestId) {
//        return tripParticipantStatusCache.isTripCancelled(tripRequestId);
//    }
//
//    public boolean isPairedUser(String tripRequestId , String userId) {
//        return tripParticipantStatusCache.isPairedUserWithTripRequestId(tripRequestId , userId);
//    }
//
//
//    public void saveTripRequest(TripRequestDTO request , List<ParticipantResponseDTO> driverListFromLocationService, List<DriverInfoResponseDTO> driverInfo ) {
//        Map<String , DriverInfoResponseDTO> driverInfoMap = driverInfo.stream()
//                .collect(Collectors.toMap(DriverInfoResponseDTO::getDriverId, d -> d));
//        TripRequest entity = TripRequestConverter.toEntity(request , driverListFromLocationService , driverInfoMap);
//        try {
//            tripRequestRepository.save(entity);
//            log.info("TripRequest saved asynchronously: {}", request.getClientTripRequestId());
//        } catch (Exception e) {
//            log.error("Failed to save TripRequest: {}", e.getMessage(), e);
//        }
//    }
//
//    public void saveTripResponse(TripResponseDTO response, String clientTripRequestId) {
//        TripResponse entity = TripResponseConverter.toEntity(response, clientTripRequestId);
//        try {
//            tripResponseRepository.save(entity);
//            log.info("TripResponse saved asynchronously: {}", clientTripRequestId);
//        } catch (Exception e) {
//            log.error("Failed to save TripResponse: {}", e.getMessage(), e);
//        }
//    }
//
//}