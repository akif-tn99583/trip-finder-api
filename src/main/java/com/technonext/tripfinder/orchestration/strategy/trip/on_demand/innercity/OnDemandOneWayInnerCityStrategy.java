package com.technonext.tripfinder.orchestration.strategy.trip.on_demand.innercity;

import com.nimbusds.jose.util.Pair;
import com.technonext.tripfinder.cache.service.TripParticipantStatusCache;
import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.exception.BusinessValidationException;
import com.technonext.tripfinder.mapper.DriverLocationConverter;
import com.technonext.tripfinder.mapper.TripRequestConverter;
import com.technonext.tripfinder.mapper.TripResponseConverter;
import com.technonext.tripfinder.model.dto.request.NotificationEvent;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.request.UserTripStatusRequestDTO;
import com.technonext.tripfinder.model.dto.response.*;
import com.technonext.tripfinder.model.entity.DriverLocation;
import com.technonext.tripfinder.model.entity.TripRequest;
import com.technonext.tripfinder.model.entity.TripResponse;
import com.technonext.tripfinder.model.entity.TripTracker;
import com.technonext.tripfinder.orchestration.annotation.TripStrategyMeta;
import com.technonext.tripfinder.repository.TripTrackerRepository;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.integration.impl.PushNotificationServiceImpl;
import com.technonext.tripfinder.service.trip.TripCurrentStatus;
import com.technonext.tripfinder.service.trip.request.DriverLocationService;
import com.technonext.tripfinder.service.trip.request.TripStatusValidator;
import com.technonext.tripfinder.service.trip.request.impl.PermanentBlockServiceImpl;
import com.technonext.tripfinder.orchestration.strategy.bidding.BiddingStrategy;
import com.technonext.tripfinder.orchestration.strategy.driver_info.DriverIdEnricherStrategy;
import com.technonext.tripfinder.orchestration.strategy.eta.EtaStrategy;
import com.technonext.tripfinder.orchestration.strategy.location.DriverFetchStrategy;
import com.technonext.tripfinder.orchestration.strategy.priority_engine.DriverPrioritizationStrategy;
import com.technonext.tripfinder.orchestration.strategy.trip.TripStrategy;
import com.technonext.tripfinder.repository.TripRequestRepository;
import com.technonext.tripfinder.repository.TripResponseRepository;
import com.technonext.tripfinder.service.integration.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.technonext.tripfinder.constants.status_dictionary.TripRequestStatusDictionary.TRIP_RESPONSE_NOT_FOUND_ERROR;
import static com.technonext.tripfinder.constants.status_dictionary.TripTrackerStatusDictionary.YOU_HAVE_ALREADY_A_TRIP;

@Slf4j
@Component("onDemandOneWayInnerCityStrategy")
@TripStrategyMeta(
        scheduleType = ScheduleType.ON_DEMAND,
        bookingType = BookingType.ONE_WAY,
        tripType = TripType.INNER_CITY
)
public class OnDemandOneWayInnerCityStrategy implements TripStrategy {

    private final TripParticipantStatusCache tripParticipantStatusCache;
    private final UserService userService;
    private final TripRequestRepository tripRequestRepository;
    private final TripResponseRepository tripResponseRepository;
    private final TripStatusValidator tripStatusValidator;
    private final DriverLocationService driverLocationService;

    private final PermanentBlockServiceImpl permanentBlockService;
    private final DriverFetchStrategy driverFetchStrategy;
    private final DriverIdEnricherStrategy driverIdEnricherStrategy;
    private final EtaStrategy etaStrategy;
    private final DriverPrioritizationStrategy priorityEngineStrategy;
    private final BiddingStrategy biddingStrategy;
    private final PushNotificationServiceImpl pushNotificationService;
    private final TripCurrentStatus tripCurrentStatus;
    private final SecurityUtils securityUtils;

    @Value("${tripfinder.service.calculate-on-type-only}")
    private boolean calculateOnTypeOnly;

    @Value("${tripfinder.service.session-timeout-minutes}")
    private Integer sessionTimeoutMinutes;

    private final String CLASS_NAME = this.getClass().getSimpleName();

    public OnDemandOneWayInnerCityStrategy(TripParticipantStatusCache tripParticipantStatusCache,
                                           UserService userService,
                                           TripRequestRepository tripRequestRepository,
                                           TripResponseRepository tripResponseRepository,
                                           TripStatusValidator tripStatusValidator,
                                           DriverLocationService driverLocationService,
                                           PermanentBlockServiceImpl permanentBlockService,
                                           DriverFetchStrategy driverFetchStrategy,
                                           DriverIdEnricherStrategy driverIdEnricherStrategy,
                                           EtaStrategy etaStrategy,
                                           DriverPrioritizationStrategy priorityEngineStrategy,
                                           BiddingStrategy biddingStrategy,
                                           PushNotificationServiceImpl pushNotificationService,
                                           TripCurrentStatus tripCurrentStatus,
                                           SecurityUtils securityUtils) {
        this.tripParticipantStatusCache = tripParticipantStatusCache;
        this.userService = userService;
        this.tripRequestRepository = tripRequestRepository;
        this.tripResponseRepository = tripResponseRepository;
        this.tripStatusValidator = tripStatusValidator;
        this.driverLocationService = driverLocationService;
        this.permanentBlockService = permanentBlockService;
        this.driverFetchStrategy = driverFetchStrategy;
        this.driverIdEnricherStrategy = driverIdEnricherStrategy;
        this.etaStrategy = etaStrategy;
        this.priorityEngineStrategy = priorityEngineStrategy;
        this.biddingStrategy = biddingStrategy;
        this.pushNotificationService = pushNotificationService;
        this.tripCurrentStatus = tripCurrentStatus;
        this.securityUtils = securityUtils;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public TripResponseDTO tripRequestProcess(TripRequestDTO tripRequest, String token) {

        String method = "tripRequestProcess";
        String userId = tripRequest.getUserId();

        log.info("{} - Started. clientTripRequestId={}, userId={}", method,
                tripRequest.getClientTripRequestId(), userId);

        String userIdFromToken = securityUtils.getCurrentUserId();
        UserTripStatusRequestDTO userTripStatusRequest = UserTripStatusRequestDTO.builder()
                .userId(userIdFromToken)
                .userType("user")
                .latitude(tripRequest.getPickup().getLatitude())
                .longitude(tripRequest.getPickup().getLongitude())
                .build();

        TripCurrentStatusResponseDTO currentStatus = tripCurrentStatus.getTripCurrentStatus(userTripStatusRequest, token);
        if(currentStatus != null && currentStatus.getTripState() != null){
            throw new BusinessValidationException(
                    YOU_HAVE_ALREADY_A_TRIP.getMessage(),
                    YOU_HAVE_ALREADY_A_TRIP.getStatusCode());
        }

        try {
            // Validate Request
            validateRequest(tripRequest);

            // Fetch User Info from User Service
            UserDetailsResponse user = getUserInfoByUserId(userId);

            // Save Trip Request
            saveTripRequest(tripRequest, new ArrayList<>(), Collections.emptyList(), user);

            // Process Bidding and get Bidding Response from Bidding Strategy
            BiddingResponseDTO bidding = biddingStrategy.getBiddingResponse(
                    tripRequest, new DpeResponseDTO(),
                    Collections.emptyList(), null, null, new ArrayList<>(), user
            );

            TripResponseDTO response = new TripResponseDTO();
            // Copy properties from bidding to response
            BeanUtils.copyProperties(bidding, response);
            response.setSessionTimeoutMinutes(sessionTimeoutMinutes);

            // Store token against trip request id
            tripParticipantStatusCache.addTokenByTripRequestId(
                    tripRequest.getClientTripRequestId(), token
            );

            // Save Trip Response
            saveTripResponse(response, tripRequest.getClientTripRequestId());

            NotificationEvent notificationEventUser =
                    pushNotificationService.buildPushNotificationEvent(
                            Channel.PUSH, userId,
                            PushNotificationTemplate.SEARCHING_DRIVER.getTitle(),
                            PushNotificationTemplate.SEARCHING_DRIVER.getBody(),
                            null, ReceiverType.USER,
                            ActionType.TRIP_SEARCHING_DRIVER
                    );

            // Publish trip request to location service for driver fetch
            // Publish push notification
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            try {
                                driverFetchStrategy.tripRequestPublisherForDriverFetch(tripRequest);
                                pushNotificationService.publishPushNotification(notificationEventUser);
                            } catch (Exception ex) {
                                log.error("After-commit side effect failed for tripId={}: {}",
                                        tripRequest.getClientTripRequestId(), ex.getMessage(), ex);
                            }
                        }
                    }
            );

            log.info("{} - End. clientTripRequestId={}, userId={}",
                    method, tripRequest.getClientTripRequestId(), userId);

            return response;

        } catch (Exception e) {
            log.error("Error in tripRequestProcess for tripId={}, userId={}: {}",
                    tripRequest.getClientTripRequestId(), userId, e.getMessage(), e);
            throw e; // rethrow to ensure original transaction rollback
        }
    }

    @Override
    public void tripRequestAddDriverToBidding( TripRequestDTO tripRequest, NearByParticipantResponseDTO event) {
        log.info("(OnDemand-OneWay-InnerCity) tripRequestDriverToBidding started in thread: {}",
                Thread.currentThread().getName());

        TripResponse tripResponseEntity = null;
        Optional<TripResponse> existing =
                tripResponseRepository.findByClientTripRequestId(
                        tripRequest.getClientTripRequestId()
                );
        if (existing.isPresent()) {
            tripResponseEntity = existing.get();
        }else {
            log.warn("TripResponse not found for clientTripRequestId={}", tripRequest.getClientTripRequestId());
            throw new BusinessValidationException(
                    TRIP_RESPONSE_NOT_FOUND_ERROR.getStatusCode(),
                    TRIP_RESPONSE_NOT_FOUND_ERROR.getMessage()
            );
        }

        String sessionId = tripResponseEntity.getSessionId();
        String token = tripParticipantStatusCache.getTokenByTripRequestId(event.getTripRequestId());
        List<ParticipantResponseDTO> currentBatch = event.getParticipants();

        String tripRequestId = tripRequest.getClientTripRequestId();
        String userId = tripRequest.getUserId();

        try {

            boolean isValid = tripStatusValidator.isTripCancelledOrPaired(tripRequestId, userId);
            if (!isValid) {

                List<String> driverIds = currentBatch.stream()
                        .map(ParticipantResponseDTO::getParticipantId).toList();

                // Enrich Driver Info
                List<DriverInfoResponseDTO> driverInfo = driverIdEnricherStrategy.enrichAndExtractIds(driverIds, token);

                //filter forward dispatch drivers
                PreFilterResult preFilterResult = permanentBlockService.preFilterForwardDispatchDrivers(currentBatch, driverInfo);
                currentBatch = preFilterResult.currentBatch();
                driverInfo = preFilterResult.driverInfo();

                // Filter Permanently Blocked Drivers
                currentBatch = permanentBlockService.filterBlockedDrivers(tripRequestId, currentBatch);

                // Update Driver Locations in Trip Request Entity
                addOrUpdateDriverLocations(tripRequestId, currentBatch, driverInfo);

                // Fetch ETA Pair
                Pair<EtaResponseDTO, EtaResponseDTO> etaPair = etaStrategy.fetchEtaPair(tripRequest, currentBatch);

                // Prioritize Drivers
                DpeResponseDTO prioritized = priorityEngineStrategy.rank(tripRequest, currentBatch, etaPair.getLeft(), driverInfo);

                // Filter to Allowed Drivers Only
                currentBatch = currentBatch.stream()
                        .filter(p -> prioritized.getAllowedDrivers().stream()
                                .anyMatch(d -> d.getDriverId().equals(p.getParticipantId())))
                        .collect(Collectors.toList());

                //Lock drivers for forward dispatch
                permanentBlockService.lockDriversForForwardDispatch(currentBatch, tripRequestId);

                // Add Drivers to Bidding
                biddingStrategy.addDriverToBidding(driverInfo, prioritized, currentBatch,
                        etaPair.getLeft(), etaPair.getRight(), sessionId);

            }
        } catch (Exception e) {
            log.error("Fatal error in tripRequestDriverToBidding for tripId={}, message={}", tripRequestId, e.getMessage(), e);
        } finally {
            log.info("End of tripRequestDriverToBidding for tripId={} in thread={}",
                    tripRequestId, Thread.currentThread().getName());
        }
    }

    private void validateRequest(TripRequestDTO request) {
        //TODO: Implement validation logic as needed
        // For example, check for null fields, valid coordinates, etc.
    }

    private void addOrUpdateDriverLocations(String tripRequestId,
                                            List<ParticipantResponseDTO> currentBatch,
                                            List<DriverInfoResponseDTO> driverInfo) {

        TripRequest tripRequest = tripRequestRepository.findByClientTripRequestId(tripRequestId);
        if (tripRequest == null) {
            throw new IllegalArgumentException("TripRequest not found for id: " + tripRequestId);
        }

        List<DriverLocation> driverLocations = DriverLocationConverter.buildDriverLocations(tripRequest, currentBatch, driverInfo);
        driverLocationService.upsertDriverLocations(tripRequest,driverLocations);

    }

    public UserDetailsResponse getUserInfoByUserId(String userId){
        return userService.getUserDetails(Map.of("userId", userId));
        //return userService.getUserDetailsDummy(Map.of("userId", userId));
    }

    public void saveTripRequest(TripRequestDTO request , List<ParticipantResponseDTO> driverListFromLocationService, List<DriverInfoResponseDTO> driverInfo, UserDetailsResponse user ) {
        Map<String , DriverInfoResponseDTO> driverInfoMap = driverInfo.stream()
                .collect(Collectors.toMap(DriverInfoResponseDTO::getDriverId, d -> d));
        TripRequest entity = TripRequestConverter.toEntity(request , driverListFromLocationService , driverInfoMap, user);
        try {
            tripRequestRepository.save(entity);
            log.info("TripRequest saved asynchronously: {}", request.getClientTripRequestId());
        } catch (Exception e) {
            log.error("Failed to save TripRequest: {}", e.getMessage(), e);
        }
    }

    public void saveTripResponse(TripResponseDTO response, String clientTripRequestId) {

        Optional<TripResponse> existing =
                tripResponseRepository.findByClientTripRequestId(clientTripRequestId);

        if (existing.isPresent()) {
            log.warn("TripResponse already exists for clientTripRequestId={}", clientTripRequestId);
            return; // idempotent exit
        }

        TripResponse entity = TripResponseConverter.toEntity(response, clientTripRequestId);
        try {
            tripResponseRepository.save(entity);
            log.info("TripResponse saved asynchronously: {}", clientTripRequestId);
        } catch (Exception e) {
            log.error("Failed to save TripResponse: {}", e.getMessage(), e);
        }
    }


}
