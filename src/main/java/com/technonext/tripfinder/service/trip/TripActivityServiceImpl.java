package com.technonext.tripfinder.service.trip;



import com.technonext.tripfinder.enam.TripStatus;
import com.technonext.tripfinder.exception.NotFoundException;
import com.technonext.tripfinder.model.dto.DriverTripActivityDTO;
import com.technonext.tripfinder.model.dto.IDriverTripActivitySummery;
import com.technonext.tripfinder.model.dto.IUserTripActivityProjection;
import com.technonext.tripfinder.model.dto.UserTripActivityDTO;
import com.technonext.tripfinder.model.dto.request.TripActivityRequestDTO;
import com.technonext.tripfinder.model.dto.request.TripTrackerLocationDTO;
import com.technonext.tripfinder.model.dto.response.*;
import com.technonext.tripfinder.model.entity.TripTracker;
import com.technonext.tripfinder.model.entity.TripTrackerLocation;
import com.technonext.tripfinder.orchestration.strategy.driver_info.DriverIdEnricherStrategy;
import com.technonext.tripfinder.repository.TripTrackerRepository;
import com.technonext.tripfinder.service.integration.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.technonext.tripfinder.constants.status_dictionary.TripActivityStatusDictionary.NO_DRIVER_DETAILS_FOUND_FROM_DRIVER_SERVICE;
import static com.technonext.tripfinder.constants.status_dictionary.TripActivityStatusDictionary.NO_TRIP_ACTIVITY;


@Service
@RequiredArgsConstructor
@Slf4j
public class TripActivityServiceImpl implements TripActivityService {

    private static final String CLASS_NAME = TripActivityServiceImpl.class.getSimpleName();
    private static final DateTimeFormatter INPUT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yy");

    private final TripTrackerRepository tripTrackerRepository;
    private final DriverIdEnricherStrategy driverIdEnricherStrategy;
    private final UserService userService;

    @Override
    public UserTripActivityResponseDTO getUserTripActivity(TripActivityRequestDTO request, String token) {
        final String method = "getTripActivity";

        log.info("{}::{} - Fetching trip activity for userId={}, statuses={}, startDate={}, endDate={}, serviceType={}",
                CLASS_NAME, method, request.getUserId(), request.getStatuses(),
                request.getStartDate(), request.getEndDate(), request.getServiceType());

        Pageable pageable = createPageable(request);
        Page<TripTracker> tripPage = fetchTripActivity(request, pageable);

        List<String> driverIds = tripPage.getContent().stream()
                .map(TripTracker::getPairedDriverId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        Map<String, DriverInfoResponseDTO> driverInfoMap;

        if (!driverIds.isEmpty()) {
            List<DriverInfoResponseDTO> driverInfoList =
                    driverIdEnricherStrategy.enrichAndExtractIds(driverIds, token);

            driverInfoMap = driverInfoList.stream()
                    .filter(d -> d.getDriverId() != null)
                    .collect(Collectors.toMap(
                            DriverInfoResponseDTO::getDriverId,
                            Function.identity(),
                            (a, b) -> a // safety in case of duplicate
                    ));
        } else {
            driverInfoMap = Collections.emptyMap();
        }

        Page<UserTripActivityDTO> responsePage = tripPage.map(
                trip -> toTripActivityDTO(trip, driverInfoMap)
        );

        if (tripPage.isEmpty()) {
            log.warn("{}::{} - No trip activity found for userId={}",
                    CLASS_NAME, method, request.getUserId());
            throw new NotFoundException(NO_TRIP_ACTIVITY.getStatusCode(), NO_TRIP_ACTIVITY.getMessage());
        }

        log.info("{}::{} - Found {} trips for userId={}",
                CLASS_NAME, method, tripPage.getTotalElements(), request.getUserId());

        return buildUserResponse(responsePage);
    }

    private Page<TripTracker> fetchTripActivity(TripActivityRequestDTO request, Pageable pageable) {

        return tripTrackerRepository.findUserTripActivity(
                request.getUserId(),
                request.getStatuses(),
                request.getStartDate(),
                request.getEndDate(),
                request.getServiceType(),
                pageable
        );

    }

    private Pageable createPageable(TripActivityRequestDTO request) {
        Sort sort = Sort.by(
                "DESC".equalsIgnoreCase(request.getSortDirection())
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC,
                request.getSortBy()
        );

        return PageRequest.of(request.getPage(), request.getSize(), sort);
    }

    private UserTripActivityResponseDTO buildUserResponse(Page<UserTripActivityDTO> tripPage) {
        return UserTripActivityResponseDTO.builder()
                .trips(tripPage.getContent())
                .currentPage(tripPage.getNumber())
                .totalPages(tripPage.getTotalPages())
                .totalElements(tripPage.getTotalElements())
                .pageSize(tripPage.getSize())
                .hasNext(tripPage.hasNext())
                .hasPrevious(tripPage.hasPrevious())
                .build();
    }

    private UserTripActivityDTO toTripActivityDTO(
            TripTracker trip,
            Map<String, DriverInfoResponseDTO> driverInfoMap
    ) {

        DriverInfoResponseDTO driver = driverInfoMap.get(trip.getPairedDriverId());

        return UserTripActivityDTO.builder()
                .tripId(trip.getTripId())
                .tripSearchId(trip.getTripSearchId())
                .tripRequestId(trip.getTripRequestId())
                .userId(trip.getUserId())
                .pairedDriverId(trip.getPairedDriverId())
                .status(trip.getStatus())

                // Service details
                .serviceType(trip.getService().getServiceType())
                .serviceOption(trip.getService().getServiceOption())
                .bookingType(trip.getService().getBookingType())
                .serviceCategory(trip.getService().getServiceCategory())
                .tripType(trip.getService().getTripType())
                .scheduleType(trip.getService().getScheduleType())

                // timestamps
                .pairedAt(trip.getPairedAt())
                .gotoPickUpAt(trip.getGotoPickUpAt())
                .arrivedAt(trip.getArrivedAt())
                .startedAt(trip.getStartedAt())
                .endedAt(trip.getEndedAt())
                .cancelledAt(trip.getCancelledAt())

                // rating
                .ratingByDriverToUser(trip.getRatingByDriverToUser())
                .ratingByUserToDriver(trip.getRatingByUserToDriver())
                .ratingValueByUser(trip.getRatingValueByUser())
                .ratingValueByDriver(trip.getRatingValueByDriver())

                // fare
                .finalFareBreakdown(trip.getFinalFareBreakdown())

                // vehicle
                .vehicleName(trip.getVehicleName())
                .vehicleModel(trip.getVehicleModel())
                .vehicleBrand(trip.getVehicleBrand())
                .vehicleYear(trip.getVehicleYear())
                .vehicleColor(trip.getVehicleColor())
                .numberPlate(trip.getNumberPlate())

                // locations (optional heavy)
                .locations(mapLocations(trip.getLocations()))

                // driver info enrichment
                .driverInfo(toDriverInfoDTO(driver))
                .timeUnit(trip.getEta().getTimeUnit())
                .distanceUnit(trip.getEta().getDistanceUnit())
                .finalPickUpEta(trip.getEta().getFinalPickUpEta())
                .finalDropOffEta(trip.getEta().getFinalDropOffEta())
                .finalPickUpDistance(trip.getEta().getPickUpDistance())
                .finalDropOffDistance(trip.getEta().getDropOffDistance())

                .build();
    }

    private UserTripActivityDTO.DriverInfoDTO toDriverInfoDTO(
            DriverInfoResponseDTO driver
    ) {
        if (driver == null) return null;

        return UserTripActivityDTO.DriverInfoDTO.builder()
                .driverId(driver.getDriverId())
                .name(driver.getName())
                .mobileNumber(driver.getMobileNumber())
                .email(driver.getEmail())
                .profilePicturePath(driver.getProfilePicturePath())
                .accountStatus(driver.getAccountStatus())
                .rating(driver.getRating())
                .totalRide(driver.getTotalRide())
                .build();
    }

    private List<TripTrackerLocationDTO> mapLocations(
            List<TripTrackerLocation> locations
    ) {
        if (locations == null || locations.isEmpty()) {
            return List.of();
        }

        return locations.stream()
                .filter(TripTrackerLocation::getActive)
                .map(this::toLocationDTO)
                .toList();
    }


    private TripTrackerLocationDTO toLocationDTO(
            TripTrackerLocation location
    ) {
        return TripTrackerLocationDTO.builder()
                .locationType(location.getLocationType())
                .latitude(location.getLatitude())
                .longitude(location.getLongitude())
                .address(location.getAddress())
                .geocodeName(location.getGeocodeName())
                .category(location.getCategory())
                .source(location.getSource())
                .accuracy(location.getAccuracy())
                .placeId(location.getPlaceId())
                .stoppageOrder(location.getStoppageOrder())
                .completed(location.getCompleted())
                .completedAt(location.getCompletedAt())
                .completedFromLatitude(location.getCompletedFromLatitude())
                .completedFromLongitude(location.getCompletedFromLongitude())
                .build();
    }

    @Override
    public DriverTripActivityResponseDTO getDriverTripActivity(TripActivityRequestDTO request , String token) {
        final String method = "getTripActivity";

        log.info("{}::{} - Fetching trip activity for userId={}, statuses={}, startDate={}, endDate={}, serviceType={}",
                CLASS_NAME, method, request.getUserId(), request.getStatuses(),
                request.getStartDate(), request.getEndDate(), request.getServiceType());

        Pageable pageable = createPageable(request);
        Page<TripTracker> tripPage = fetchDriverTripActivity(request, pageable);

        List<String> userIds = tripPage.getContent().stream()
                .map(TripTracker::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        Map<String, UserDetailsResponse> userInfoMap =
                userIds.stream()
                        .map(this::getUserInfoByUserId)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toMap(
                                UserDetailsResponse::getUserId,
                                Function.identity(),
                                (a, b) -> a // safeguard for duplicates
                        ));


        Page<DriverTripActivityDTO> responsePage = tripPage.map(
                trip -> toDriverTripActivityDTO(trip, userInfoMap)
        );

        if (tripPage.isEmpty()) {
            log.warn("{}::{} - No trip activity found for DriverId={}",
                    CLASS_NAME, method, request.getUserId());
            throw new NotFoundException(NO_TRIP_ACTIVITY.getStatusCode(), NO_TRIP_ACTIVITY.getMessage());
        }

        log.info("{}::{} - Found {} trips for DriverId={}",
                CLASS_NAME, method, tripPage.getTotalElements(), request.getUserId());

        return buildDriverResponse(responsePage);
    }

    private Page<TripTracker> fetchDriverTripActivity(TripActivityRequestDTO request, Pageable pageable) {

        return tripTrackerRepository.findDriverTripActivity(
                request.getUserId(),
                request.getStatuses(),
                request.getStartDate(),
                request.getEndDate(),
                request.getServiceType(),
                pageable
        );

    }

    public UserDetailsResponse getUserInfoByUserId(String userId){
        return userService.getUserDetails(Map.of("userId", userId));
        //return userService.getUserDetailsDummy(Map.of("userId", userId));
    }

    private DriverTripActivityResponseDTO buildDriverResponse(Page<DriverTripActivityDTO> tripPage) {
        return DriverTripActivityResponseDTO.builder()
                .trips(tripPage.getContent())
                .currentPage(tripPage.getNumber())
                .totalPages(tripPage.getTotalPages())
                .totalElements(tripPage.getTotalElements())
                .pageSize(tripPage.getSize())
                .hasNext(tripPage.hasNext())
                .hasPrevious(tripPage.hasPrevious())
                .build();
    }

    private DriverTripActivityDTO toDriverTripActivityDTO(
            TripTracker trip,
            Map<String, UserDetailsResponse> driverInfoMap
    ) {

        UserDetailsResponse user = driverInfoMap.get(trip.getUserId());

        return DriverTripActivityDTO.builder()
                .tripId(trip.getTripId())
                .tripSearchId(trip.getTripSearchId())
                .tripRequestId(trip.getTripRequestId())
                .userId(trip.getUserId())
                .pairedDriverId(trip.getPairedDriverId())
                .status(trip.getStatus())

                // Service details
                .serviceType(trip.getService().getServiceType())
                .serviceOption(trip.getService().getServiceOption())
                .bookingType(trip.getService().getBookingType())
                .serviceCategory(trip.getService().getServiceCategory())
                .tripType(trip.getService().getTripType())
                .scheduleType(trip.getService().getScheduleType())

                // timestamps
                .pairedAt(trip.getPairedAt())
                .gotoPickUpAt(trip.getGotoPickUpAt())
                .arrivedAt(trip.getArrivedAt())
                .startedAt(trip.getStartedAt())
                .endedAt(trip.getEndedAt())
                .cancelledAt(trip.getCancelledAt())

                // rating
                .ratingByDriverToUser(trip.getRatingByDriverToUser())
                .ratingByUserToDriver(trip.getRatingByUserToDriver())
                .ratingValueByUser(trip.getRatingValueByUser())
                .ratingValueByDriver(trip.getRatingValueByDriver())

                // fare
                .finalFareBreakdown(trip.getFinalFareBreakdown())

                // vehicle
                .vehicleName(trip.getVehicleName())
                .vehicleModel(trip.getVehicleModel())
                .vehicleBrand(trip.getVehicleBrand())
                .vehicleYear(trip.getVehicleYear())
                .vehicleColor(trip.getVehicleColor())
                .numberPlate(trip.getNumberPlate())

                // locations (optional heavy)
                .locations(mapLocations(trip.getLocations()))
                .userInfo(user)
                .timeUnit(trip.getEta().getTimeUnit())
                .distanceUnit(trip.getEta().getDistanceUnit())
                .finalPickUpEta(trip.getEta().getFinalPickUpEta())
                .finalDropOffEta(trip.getEta().getFinalDropOffEta())
                .finalPickUpDistance(trip.getEta().getPickUpDistance())
                .finalDropOffDistance(trip.getEta().getDropOffDistance())

                .build();
    }

    @Override
    public List<DriverTripActivitySummeryDTO> getDriverTripsSummery(
            String driverId, TripStatus status, String startDate, String endDate
    ) {
        Instant startInstant = parseStartDate(startDate);
        Instant endInstant = parseEndDate(endDate);

        List<IDriverTripActivitySummery> tripActivities =
                tripTrackerRepository.findDriverTripActivitySummery(
                        driverId,status.name(), startInstant, endInstant
                );

        return groupByDate(tripActivities);
    }

    public List<DriverTripActivitySummeryDTO> groupByDate(
            List<IDriverTripActivitySummery> trips
    ) {

        if (trips == null || trips.isEmpty()) {
            return Collections.emptyList();
        }

        return trips.stream()
                .collect(Collectors.groupingBy(
                        IDriverTripActivitySummery::getDate, // DD/MM/YY
                        LinkedHashMap::new,                  // preserve order
                        Collectors.toList()
                ))
                .values()
                .stream()
                .map(this::buildDaySummary)
                .toList();
    }

    private DriverTripActivitySummeryDTO buildDaySummary(
            List<IDriverTripActivitySummery> dayTrips
    ) {

        List<DriverTripActivitySummaryResponseDTO> driverTripActivitySummaryResponseDTOS =  dayTrips.stream()
                .map(d -> DriverTripActivitySummaryResponseDTO.builder()
                        .tripId(d.getTripId())
                        .status(d.getStatus())
                        .formattedDate(d.getFormattedDate())
                        .dayOfWeek(d.getDayOfWeek())
                        .rideTime(d.getRideTime())
                        .date(d.getDate())
                        .fullDisplay(d.getFullDisplay())
                        .finalFare(d.getFinalFare())
                        .pairedAt(d.getPairedAt())
                        .paymentMethod(d.getPaymentMethod())
                        .serviceType(d.getServiceType())
                        .serviceOption(d.getServiceOption())
                        .serviceCategory(d.getServiceCategory())
                        .bookingType(d.getBookingType())
                        .tripType(d.getTripType())
                        .scheduleType(d.getScheduleType())
                        .ratingByDriverToUser(d.getRatingByDriverToUser())
                        .ratingByUserToDriver(d.getRatingByUserToDriver())
                        .ratingValueByUser(d.getRatingValueByUser())
                        .ratingValueByDriver(d.getRatingValueByDriver())
                        .ratingId(d.getRatingId())
                        .build()
                )
                .toList();
        DriverTripActivitySummeryDTO dto = new DriverTripActivitySummeryDTO();

        // total trips
        dto.setTotalTrips(dayTrips.size());

        // collect non-null fares
        List<Double> fares = dayTrips.stream()
                .map(IDriverTripActivitySummery::getFinalFare)
                .filter(Objects::nonNull)
                .toList();

        // rule: if all fares are null → totalEarnings = null
        dto.setTotalEarnings(fares.isEmpty() ? null :
                fares.stream().mapToDouble(Double::doubleValue).sum()
        );

        // header date info (same for all in group)
        IDriverTripActivitySummery first = dayTrips.get(0);
        dto.setFormatedDate(first.getFormattedDate());
        dto.setDayOfWeek(first.getDayOfWeek());
        dto.setDate(first.getDate());

        // activities
        dto.setTripActivity(driverTripActivitySummaryResponseDTOS);

        return dto;
    }


    private Instant parseStartDate(String date) {
        if (date == null || date.isBlank()) return null;

        LocalDate localDate = LocalDate.parse(date); // ISO yyyy-MM-dd
        return localDate.atStartOfDay(ZoneOffset.UTC).toInstant();
    }

    private Instant parseEndDate(String date) {
        if (date == null || date.isBlank()) return null;

        LocalDate localDate = LocalDate.parse(date);
        return localDate
                .plusDays(1)
                .atStartOfDay(ZoneOffset.UTC)
                .minusNanos(1)
                .toInstant();
    }



    @Override
    public DriverTripActivityDTO getDriverTripActivityByTripId(String tripId , String token) {
        final String method = "getDriverTripActivityByTripId";

        log.info("{}::{} - Fetching trip activity for tripId={}",
                CLASS_NAME, method, tripId);

        TripTracker trip = tripTrackerRepository.findByTripId(tripId);

        UserDetailsResponse userInfo = getUserInfoByUserId(trip.getUserId());

        return toDriverTripActivityDTO(trip, userInfo);
    }

    private DriverTripActivityDTO toDriverTripActivityDTO(
            TripTracker trip,
            UserDetailsResponse driverInfo
    ) {

        UserDetailsResponse user = driverInfo;

        FinalFareResponseDTO finalFareResponseDTO = trip.getFinalFareBreakdown();

        // remove user info from fare breakdown
        if(finalFareResponseDTO != null){
            finalFareResponseDTO.setUser(null);
        }

        return DriverTripActivityDTO.builder()
                .tripId(trip.getTripId())
                .tripSearchId(trip.getTripSearchId())
                .tripRequestId(trip.getTripRequestId())
                .userId(trip.getUserId())
                .pairedDriverId(trip.getPairedDriverId())
                .status(trip.getStatus())

                // Service details
                .serviceType(trip.getService().getServiceType())
                .serviceOption(trip.getService().getServiceOption())
                .bookingType(trip.getService().getBookingType())
                .serviceCategory(trip.getService().getServiceCategory())
                .tripType(trip.getService().getTripType())
                .scheduleType(trip.getService().getScheduleType())

                // timestamps
                .pairedAt(trip.getPairedAt())
                .gotoPickUpAt(trip.getGotoPickUpAt())
                .arrivedAt(trip.getArrivedAt())
                .startedAt(trip.getStartedAt())
                .endedAt(trip.getEndedAt())
                .cancelledAt(trip.getCancelledAt())

                // rating
                .ratingByDriverToUser(trip.getRatingByDriverToUser())
                .ratingByUserToDriver(trip.getRatingByUserToDriver())
                .ratingValueByUser(trip.getRatingValueByUser())
                .ratingValueByDriver(trip.getRatingValueByDriver())
                .ratingId(trip.getRatingId())

                // fare
                .finalFareBreakdown(finalFareResponseDTO)

                // vehicle
                .vehicleName(trip.getVehicleName())
                .vehicleModel(trip.getVehicleModel())
                .vehicleBrand(trip.getVehicleBrand())
                .vehicleYear(trip.getVehicleYear())
                .vehicleColor(trip.getVehicleColor())
                .numberPlate(trip.getNumberPlate())

                // locations (optional heavy)
                .locations(mapLocations(trip.getLocations()))
                .userInfo(user)
                .timeUnit(trip.getEta().getTimeUnit())
                .distanceUnit(trip.getEta().getDistanceUnit())
                .finalPickUpEta(trip.getEta().getFinalPickUpEta())
                .finalDropOffEta(trip.getEta().getFinalDropOffEta())
                .finalPickUpDistance(trip.getEta().getFinalPickUpDistance())
                .finalDropOffDistance(trip.getEta().getFinalDropOffDistance())

                .build();
    }

//    @Override
//    public List<UserTripActivitySummeryDTO> getUserTripActivitySummery(
//            String userId,
//            String startDate,
//            String endDate
//    ) {
//
//        Instant start = parseStartDate(startDate);
//        Instant end = parseEndDate(endDate);
//        List<IUserTripActivityProjection> tripActivities =
//                tripTrackerRepository.findUserTripActivitySummery(
//                        userId, start, end
//                );
//
//        return groupByDateForUser(tripActivities);
//    }

    @Override
    public PaginatedResponse<UserTripActivityProjectionDTO> getUserTripActivitySummery(
            String userId,
            String serviceType,
            String startDate,
            String endDate,
            Pageable pageable) {

        Instant start = parseStartDate(startDate);
        Instant end = parseEndDate(endDate);

        List<IUserTripActivityProjection> userTripActivitySummery = tripTrackerRepository.findUserTripActivitySummery(
                userId, serviceType, start, end
        );
        List<UserTripActivityProjectionDTO> userTripActivityProjectionDTOS = userTripActivitySummery.stream()
                .map(p -> UserTripActivityProjectionDTO.builder()
                        .tripId(p.getTripId())
                        .status(p.getStatus())
                        .finalFare(p.getFinalFare())
                        .pairedAt(p.getPairedAt())
                        .paymentMethod(p.getPaymentMethod())
                        .serviceType(p.getServiceType())
                        .serviceOption(p.getServiceOption())
                        .serviceCategory(p.getServiceCategory())
                        .bookingType(p.getBookingType())
                        .tripType(p.getTripType())
                        .scheduleType(p.getScheduleType())
                        .address(p.getAddress())
                        .geocodeName(p.getGeocodeName())
                        .ratingByDriverToUser(p.getRatingByDriverToUser())
                        .ratingByUserToDriver(p.getRatingByUserToDriver())
                        .ratingId(p.getRatingId())
                        .build()
                )
                .toList();

        Page<UserTripActivityProjectionDTO> page = toPage(userTripActivityProjectionDTOS, pageable);

        return PaginatedResponse.from(page);
    }

//    public List<UserTripActivitySummeryDTO> groupByDateForUser(
//            List<IUserTripActivityProjection> trips
//    ) {
//
//        if (trips == null || trips.isEmpty()) {
//            return Collections.emptyList();
//        }
//
//        return trips.stream()
//                .collect(Collectors.groupingBy(
//                        IUserTripActivityProjection::getDate, // DD/MM/YY
//                        LinkedHashMap::new,                  // preserve order
//                        Collectors.toList()
//                ))
//                .values()
//                .stream()
//                .map(this::buildDaySummaryForUser)
//                .toList();
//    }

//    private UserTripActivitySummeryDTO buildDaySummaryForUser(
//            List<IUserTripActivityProjection> dayTrips
//    ) {
//
//        UserTripActivitySummeryDTO dto = new UserTripActivitySummeryDTO();
//
//        // total trips
//        dto.setTotalTrips(dayTrips.size());
//
//        // header date info (same for all in group)
//        IUserTripActivityProjection first = dayTrips.get(0);
//        dto.setDisplayDate(first.getDisplayDate());
//        dto.setDate(first.getDate());
//
//        // activities
//        dto.setTripActivity(dayTrips);
//
//        return dto;
//    }

    @Override
    public UserTripActivityDTO getUserTripActivityByTripId(String tripId, String token) {
        final String method = "getUserTripActivityByTripId";

        log.info("{}::{} - Fetching trip activity for tripId={}",
                CLASS_NAME, method, tripId);

        Map<String, DriverInfoResponseDTO> driverInfoMap;
        TripTracker trip = tripTrackerRepository.findByTripId(tripId);
        List<DriverInfoResponseDTO> driverInfo = driverIdEnricherStrategy.enrichAndExtractIds(List.of(trip.getPairedDriverId()), token);
        if(driverInfo.isEmpty()) {
            throw new NotFoundException(
                    NO_DRIVER_DETAILS_FOUND_FROM_DRIVER_SERVICE.getStatusCode(),
                    NO_DRIVER_DETAILS_FOUND_FROM_DRIVER_SERVICE.getMessage() + " for driverId: " + trip.getPairedDriverId());
        }
        return toUserTripActivityDTO(trip , driverInfo);
    }

    private UserTripActivityDTO toUserTripActivityDTO(
            TripTracker trip,
            List<DriverInfoResponseDTO> driverInfoMap
    ) {

        DriverInfoResponseDTO driver = driverInfoMap.get(0);

        FinalFareResponseDTO finalFareResponseDTO = trip.getFinalFareBreakdown();

        // remove driver info from fare breakdown
        if(finalFareResponseDTO != null){
            finalFareResponseDTO.setDriver(null);
        }

        return UserTripActivityDTO.builder()
                .tripId(trip.getTripId())
                .tripSearchId(trip.getTripSearchId())
                .tripRequestId(trip.getTripRequestId())
                .userId(trip.getUserId())
                .pairedDriverId(trip.getPairedDriverId())
                .status(trip.getStatus())

                // Service details
                .serviceType(trip.getService().getServiceType())
                .serviceOption(trip.getService().getServiceOption())
                .bookingType(trip.getService().getBookingType())
                .serviceCategory(trip.getService().getServiceCategory())
                .tripType(trip.getService().getTripType())
                .scheduleType(trip.getService().getScheduleType())

                // timestamps
                .pairedAt(trip.getPairedAt())
                .gotoPickUpAt(trip.getGotoPickUpAt())
                .arrivedAt(trip.getArrivedAt())
                .startedAt(trip.getStartedAt())
                .endedAt(trip.getEndedAt())
                .cancelledAt(trip.getCancelledAt())

                // rating
                .ratingByDriverToUser(trip.getRatingByDriverToUser())
                .ratingByUserToDriver(trip.getRatingByUserToDriver())
                .ratingValueByUser(trip.getRatingValueByUser())
                .ratingValueByDriver(trip.getRatingValueByDriver())
                .ratingId(trip.getRatingId())

                // fare
                .finalFareBreakdown(finalFareResponseDTO)

                // vehicle
                .vehicleName(trip.getVehicleName())
                .vehicleModel(trip.getVehicleModel())
                .vehicleBrand(trip.getVehicleBrand())
                .vehicleYear(trip.getVehicleYear())
                .vehicleColor(trip.getVehicleColor())
                .numberPlate(trip.getNumberPlate())

                // locations (optional heavy)
                .locations(mapLocations(trip.getLocations()))

                // driver info enrichment
                .driverInfo(toDriverInfoDTO(driver))
                .timeUnit(trip.getEta().getTimeUnit())
                .distanceUnit(trip.getEta().getDistanceUnit())
                .finalPickUpEta(trip.getEta().getFinalPickUpEta())
                .finalDropOffEta(trip.getEta().getFinalDropOffEta())
                .finalPickUpDistance(trip.getEta().getPickUpDistance())
                .finalDropOffDistance(trip.getEta().getDropOffDistance())

                .build();
    }

    private <T> Page<T> toPage(List<T> list, Pageable pageable) {
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), list.size());

        List<T> content = start >= list.size()
                ? Collections.emptyList()
                : list.subList(start, end);

        return new PageImpl<>(content, pageable, list.size());
    }


}
