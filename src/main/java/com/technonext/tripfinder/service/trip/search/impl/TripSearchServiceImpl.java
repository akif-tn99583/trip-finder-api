package com.technonext.tripfinder.service.trip.search.impl;

import com.technonext.tripfinder.cache.service.TripSearchCacheService;
import com.technonext.tripfinder.enam.ServiceType;
import com.technonext.tripfinder.enam.TripType;
import com.technonext.tripfinder.exception.BadRequestException;
import com.technonext.tripfinder.exception.BusinessValidationException;
import com.technonext.tripfinder.exception.NotFoundException;
import com.technonext.tripfinder.exception.TripProcessingException;
import com.technonext.tripfinder.mapper.*;
import com.technonext.tripfinder.model.dto.LatLng;
import com.technonext.tripfinder.model.dto.LocationDTO;
import com.technonext.tripfinder.model.dto.ServiceTripKey;
import com.technonext.tripfinder.model.dto.request.*;
import com.technonext.tripfinder.model.dto.response.*;
import com.technonext.tripfinder.model.entity.TripSearchRequest;
import com.technonext.tripfinder.model.entity.TripSearchResponse;
import com.technonext.tripfinder.publishers.TripFinderSearchRequestPublisher;
import com.technonext.tripfinder.repository.TripSearchRequestRepository;
import com.technonext.tripfinder.repository.TripSearchResponseRepository;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.integration.EtaService;
import com.technonext.tripfinder.service.integration.FareService;
import com.technonext.tripfinder.service.integration.LocationService;
import com.technonext.tripfinder.service.integration.PromoService;
import com.technonext.tripfinder.service.internal.SuggestedServiceMappingService;
import com.technonext.tripfinder.service.trip.search.TripSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static com.technonext.tripfinder.constants.status_dictionary.TripSearchStatusDictionary.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripSearchServiceImpl implements TripSearchService {
    private final EtaService etaService;
    private final FareService fareService;
    private final LocationService locationService;
    private final SecurityUtils securityUtils;
    private final TripSearchCacheService cacheService;
    private final PromoService promoService;
    private final TripFinderSearchRequestPublisher tripFinderSearchRequestPublisher;
    private final SuggestedServiceMappingService suggestedServiceMappingService;
    private final TripSearchRequestRepository tripSearchRequestRepository;
    private final TripSearchResponseRepository tripSearchResponseRepository;

    @Value("${tripfinder.service.calculate-on-type-only:false}")
    private Boolean calculateOnTypeOnly;

    private final String CLASS_NAME = this.getClass().getSimpleName();

    @Override
    public TripSearchResponseDTO tripSearchProcess(TripSearchRequestDTO request, String token) {
        final String method = "tripSearchProcess";
        UUID tripSearchId = UUID.randomUUID();

        // Initialize
        request.setUserId(securityUtils.getCurrentUserId());
        request.setTripSearchId(tripSearchId);

        ZoneInfoDTO zoneInfo = new ZoneInfoDTO();
        List<TripSearchResponseDTO.Services> servicesList = new ArrayList<>();

        TripSearchResponseDTO response = initializeResponse(request, tripSearchId);
        TripTypeRequestDTO tripTypeRequest = TripTypeRequestMapper.mapToTripTypeRequest(request);

        saveTripSearchRequest(request);

        try {
            log.info("{}::{} - Trip search started. tripSearchId={}, userId={}", CLASS_NAME, method, tripSearchId, request.getUserId());

            cacheService.saveRequest(tripSearchId, request);

            // Resolve zone info
            populateZoneInfo(request, zoneInfo, token);

            // Fetch service mapping
            List<SuggestedServiceTypeOptionNameDTO> services = fetchSuggestedServices(request, tripTypeRequest, token);

            if (services.isEmpty()) {
                throw new BusinessValidationException(
                        NO_SERVICE_FOUND_ERROR.getStatusCode(),
                        NO_SERVICE_FOUND_ERROR.getMessage());
            }

            // Map with external data (ETA, Fare, Promo, etc.)
            mapWithExternalData(response, servicesList, request, services , zoneInfo, token);

            // Build and cache response
            response.setServices(servicesList);
            response.setServiceCount(servicesList.size());

            cacheService.saveResponse(tripSearchId, response);
            saveTripSearchResponse(response);

            publishTripSearchToKafka(request.getUserId(), request, tripTypeRequest, token);

            log.info("{}::{} - Trip search completed successfully. tripSearchId={}, servicesCount={}",
                    CLASS_NAME, method, tripSearchId, servicesList.size());

            // Sort services by priority
            sortServices(response);

            return response;

        } catch (Exception e) {
            log.error("{}::{} - Trip search process failed. userId={}, tripSearchId={}, error={}",
                    CLASS_NAME, method, request.getUserId(), tripSearchId, e.getMessage(), e);
            throw e;
        }

    }

    private TripSearchResponseDTO initializeResponse(TripSearchRequestDTO request, UUID tripSearchId) {
        TripSearchResponseDTO response = new TripSearchResponseDTO();
        response.setUserId(request.getUserId());
        response.setCalculateOnTypeOnly(calculateOnTypeOnly);
        response.setTripSearchId(tripSearchId);

        if (request.getTripDetails() != null && request.getTripDetails().getSuggestedServiceId() != null) {
            response.setSuggestedServiceId(request.getTripDetails().getSuggestedServiceId());
            response.setSuggestedServiceName(request.getTripDetails().getSuggestedServiceName());
        }

        return response;
    }

    private List<SuggestedServiceTypeOptionNameDTO> fetchSuggestedServices(
            TripSearchRequestDTO request,
            TripTypeRequestDTO tripTypeRequest,
            String token) {

        try {
            log.info("{}::fetchSuggestedServices - Fetching trip type and service options. tripSearchId={}",
                    CLASS_NAME, request.getTripSearchId());

            List<TripTypeResponseDTO> tripTypeResponse = locationService.getTripType(tripTypeRequest, token);

            Set<ServiceTripKey> tripTypeKeySet =
                    tripTypeResponse.stream()
                            .map(t -> new ServiceTripKey(t.getServiceType(), t.getTripType()))
                            .collect(Collectors.toSet());


            List<SuggestedServiceTypeOptionNameDTO> suggestedServiceTypeOptionNameList = suggestedServiceMappingService.getSuggestedServiceTypeOptionName(
                    null,
                    request.getTripDetails().getBookingType(),
                    request.getTripDetails().getServiceCategory(),
                    request.getTripDetails().getScheduleType());

            return suggestedServiceTypeOptionNameList.stream()
                    .filter(s ->
                            tripTypeKeySet.contains(
                                    new ServiceTripKey(s.getServiceType(), s.getTripType())
                            )
                    )
                    .toList();

        } catch (Exception e) {
            log.error("{}::fetchSuggestedServices - Failed to fetch services or trip type. tripSearchId={}, error={}",
                    CLASS_NAME, request.getTripSearchId(), e.getMessage(), e);
            throw new TripProcessingException(
                    FAILED_SUGGESTED_SERVICE_ERROR.getStatusCode(),
                    FAILED_SUGGESTED_SERVICE_ERROR.getMessage());
        }
    }

    private void sortServices(TripSearchResponseDTO response) {
        if (response.getServices() == null || response.getServices().isEmpty()) return;

        response.getServices().sort(
                Comparator.comparing(TripSearchResponseDTO.Services::getAdminBoast, Comparator.reverseOrder())
                        .thenComparing(TripSearchResponseDTO.Services::getMaxPromo, Comparator.reverseOrder())
                        .thenComparing(TripSearchResponseDTO.Services::getFrequency, Comparator.reverseOrder())
        );

        log.info("{}::sortServices - Services sorted by priority. tripSearchId={}, count={}",
                CLASS_NAME, response.getTripSearchId(), response.getServices().size());
    }

    public void mapWithExternalData(
            TripSearchResponseDTO response,
            List<TripSearchResponseDTO.Services> servicesList,
            TripSearchRequestDTO request,
            List<SuggestedServiceTypeOptionNameDTO> services,
            ZoneInfoDTO zoneInfo,
            String token) {

        final String method = "mapWithExternalData";
        log.info("{}::{} - Starting trip search data mapping for services={}", CLASS_NAME, method, services.size());

        List<ServiceCriteriaDTO> serviceDetails = ServiceDetailsSearchConverter
                .convertToServiceDetailsSearchDTOs(services);

        // Step 1: Fetch ETA
        EtaSearchResponseDTO eta = fetchEtaData(request, zoneInfo, serviceDetails);

        // Step 2: Fetch Promo
        PromoSearchResponseDTO promo = fetchPromoData(request, serviceDetails, zoneInfo, token);

        // Step 3: Fetch Fare
        FareSearchResponseDTO fare = fetchFareData(request, eta, promo, zoneInfo, token);

        // Step 4: Fetch Admin Service Configurations
        List<ServiceConfigurationResponseDTO> adminConfigs = fetchAdminConfigs();

        // Step 5: Map final response
        buildServiceEntries(response, servicesList, services, request, eta, fare, promo, adminConfigs);
    }

    private EtaSearchResponseDTO fetchEtaData(
            TripSearchRequestDTO request,
            ZoneInfoDTO zoneInfo,
            List<ServiceCriteriaDTO> serviceDetails) {

        final String method = "fetchEtaData";
        try {
            log.info("{}::{} - Fetching ETA for tripSearchId={}", CLASS_NAME, method, request.getTripSearchId());

            List<EtaSearchRequestDTO.stoppageLatLng> stoppages = Optional.ofNullable(request.getStoppages())
                    .orElse(Collections.emptyList())
                    .stream()
                    .map(s -> new EtaSearchRequestDTO.stoppageLatLng(s.getLatitude(), s.getLongitude(), s.getStoppageOrder()))
                    .toList();

            EtaSearchRequestDTO etaSearchRequestDTO = EtaSearchRequestDTO.builder()
                    .tripSearchId(request.getTripSearchId())
                    .userId(request.getUserId())
                    .calculateOnTypeOnly(calculateOnTypeOnly)
                    .zoneInfo(zoneInfo)
                    .pickup(new LatLng(request.getPickup().getLatitude(), request.getPickup().getLongitude()))
                    .drop(new LatLng(request.getDrop().getLatitude(), request.getDrop().getLongitude()))
                    .sourceLocation(new LatLng(request.getSourceLocation().getLatitude(), request.getSourceLocation().getLongitude()))
                    .stoppages(stoppages)
                    .services(serviceDetails)
                    .build();

            EtaSearchResponseDTO eta = etaService.calculateSearchEta(etaSearchRequestDTO);

            log.info("{}::{} - ETA calculated successfully for {} services", CLASS_NAME, method, eta.getEtas().size());
            return eta;

        } catch (Exception e) {
            log.error("{}::{} - Failed to fetch ETA", CLASS_NAME, method, e);
            throw new TripProcessingException(FAILED_FETCH_ETA_ERROR.getStatusCode(), FAILED_FETCH_ETA_ERROR.getMessage());
        }
    }

    private PromoSearchResponseDTO fetchPromoData(
            TripSearchRequestDTO request,
            List<ServiceCriteriaDTO> serviceDetails,
            ZoneInfoDTO zoneInfo,
            String token) {

        final String method = "fetchPromoData";
        try {
            PromoSearchRequestDTO promoRequest = PromoSearchRequestDTO.builder()
                    .tripSearchId(request.getTripSearchId())
                    .userId(request.getUserId())
                    .calculateOnTypeOnly(calculateOnTypeOnly)
                    .zoneInfo(zoneInfo)
                    .services(serviceDetails)
                    .build();

            log.info("{}::{} - Fetching promo for tripSearchId={}", CLASS_NAME, method, request.getTripSearchId());
            PromoSearchResponseDTO promo = promoService.getPromo(promoRequest, token);

            log.info("{}::{} - Promo fetched successfully. hasAvailablePromos={}, rules={}",
                    CLASS_NAME, method, promo.isHasAvailablePromos(), promo.getServiceWiseRules().size());
            return promo;

        } catch (Exception e) {
            log.warn("{}::{} - Promo fetch failed, continuing without promo", CLASS_NAME, method, e);
            return null;
        }
    }

    private FareSearchResponseDTO fetchFareData(
            TripSearchRequestDTO request,
            EtaSearchResponseDTO eta,
            PromoSearchResponseDTO promo,
            ZoneInfoDTO zoneInfo,
            String token) {

        final String method = "fetchFareData";
        try {
            PromoSearchResponseDTO finalPromo = promo;

            List<FareSearchRequestDTO.Services> fareServices = eta.getEtas().stream()
                    .map(e -> FareSearchRequestDTO.Services.builder()
                            .service(e.getService())
                            .surgeMultiplier(1.0) //TODO: integrate surge multiplier logic
                            .pickUpEta(e.getPickUpEta())
                            .dropOffEta(e.getDropOffEta())
                            .pickUpDistance(e.getPickUpDistance())
                            .dropOffDistance(e.getDropOffDistance())
                            .availablePromoRules(
                                    Optional.ofNullable(finalPromo)
                                            .map(p -> p.getServiceWiseRules().stream()
                                                    .filter(rule ->
                                                            (rule.getService().getServiceType() == null ||
                                                                    rule.getService().getServiceType() == e.getService().getServiceType()) &&
                                                                    (rule.getService().getServiceOption() == null ||
                                                                            rule.getService().getServiceOption() == e.getService().getServiceOption()))
                                                    .flatMap(rule -> rule.getAvailablePromoRules().stream())
                                                    .toList())
                                            .orElse(Collections.emptyList()))
                            .build())
                    .toList();

            FareSearchRequestDTO fareRequest = FareSearchRequestDTO.builder()
                    .tripSearchId(request.getTripSearchId().toString())
                    .timeUnit(eta.getTimeUnit())
                    .distanceUnit(eta.getDistanceUnit())
                    .calculateOnTypeOnly(calculateOnTypeOnly)
                    .userId(request.getUserId())
                    .zoneInfo(zoneInfo)
                    .isCancelled(false)
                    .services(fareServices)
                    .build();


            log.info("{}::{} - Calculating fare for tripSearchId={}", CLASS_NAME, method, request.getTripSearchId());
            FareSearchResponseDTO fare = fareService.calculateSearchFare(fareRequest, token);

            log.info("{}::{} - Fare calculated successfully for {} services", CLASS_NAME, method, fare.getFareEstimates().size());
            return fare;

        } catch (Exception e) {
            log.error("{}::{} - Failed to fetch Fare", CLASS_NAME, method, e);
            throw new TripProcessingException(FAILED_FETCH_FARE_ERROR.getStatusCode(), FAILED_FETCH_FARE_ERROR.getMessage());
        }
    }

    private List<ServiceConfigurationResponseDTO> fetchAdminConfigs() {
        final String method = "fetchAdminConfigs";
        try {
            log.info("{}::{} - Fetching suggested service configurations", CLASS_NAME, method);
            return suggestedServiceMappingService.getServiceConfigurations(calculateOnTypeOnly);
        } catch (Exception e) {
            log.warn("{}::{} - Failed to fetch admin service configurations", CLASS_NAME, method, e);
            return Collections.emptyList();
        }
    }

    private void buildServiceEntries(
            TripSearchResponseDTO response,
            List<TripSearchResponseDTO.Services> servicesList,
            List<SuggestedServiceTypeOptionNameDTO> services,
            TripSearchRequestDTO request,
            EtaSearchResponseDTO eta,
            FareSearchResponseDTO fare,
            PromoSearchResponseDTO promo,
            List<ServiceConfigurationResponseDTO> adminConfigs) {

        final String method = "buildServiceEntries";
        log.info("{}::{} - Building final service entries", CLASS_NAME, method);

        servicesList.addAll(
                services.stream()
                        .map(s -> buildServiceEntry(s, request, eta, fare, promo, adminConfigs))
                        .toList()
        );

        response.setTimeUnit(eta.getTimeUnit());
        response.setDistanceUnit(eta.getDistanceUnit());
        response.setSourceToPickupEtaDuration(eta.getSourceToPickupEtaDuration());

        log.info("{}::{} - Successfully mapped {} services", CLASS_NAME, method, servicesList.size());
    }

    private TripSearchResponseDTO.Services buildServiceEntry(
            SuggestedServiceTypeOptionNameDTO s,
            TripSearchRequestDTO request,
            EtaSearchResponseDTO eta,
            FareSearchResponseDTO fare,
            PromoSearchResponseDTO promo,
            List<ServiceConfigurationResponseDTO> adminBoost) {

        final String method = "buildServiceEntry";
        log.info("[{}.{}] Called with ServiceTypeOptionDTO: {}", getClass().getSimpleName(), method, s);

        try {
            // 1 find matching Fare
            FareSearchResponseDTO.FareEstimate fareEstimate = findMatchingFare(fare, s);

            // 2 find matching ETA
            EtaSearchResponseDTO.ETAs etaEstimate = findMatchingEta(eta, s);

            // 3 find matching Promos
            List<AvailablePromoRulesDTO> promoRules = extractMatchingPromoRules(promo, s);

            // 4️ build base service details
            TripSearchResponseDTO.Services service = new TripSearchResponseDTO.Services();
            buildBaseServiceDetails(service, s, etaEstimate, fareEstimate, promoRules);

            // 5️ set ranking and flags
            service.setFrequency(0); // TODO: implement frequency logic if needed
            service.setMaxPromo(getMaxPromo(promoRules));
            service.setAdminBoast(isAdminBoosted(adminBoost, s));

            log.info("[{}.{}] Successfully built service entry: {}", getClass().getSimpleName(), method, service);
            return service;

        } catch (Exception e) {
            log.error("[{}.{}] Error building service entry for ServiceTypeOptionDTO: {}, error: {}",
                    getClass().getSimpleName(), method, s, e.getMessage(), e);
            throw new TripProcessingException(
                    FAILED_TO_BUILD_SERVICE_ENTITY_ERROR.getStatusCode(),
                    FAILED_TO_BUILD_SERVICE_ENTITY_ERROR.getMessage());
        }
    }

    private FareSearchResponseDTO.FareEstimate findMatchingFare(FareSearchResponseDTO fare, SuggestedServiceTypeOptionNameDTO s) {
        return fare.getFareEstimates().stream()
                .filter(f -> matchesService(f.getService(), s))
                .findFirst()
                .orElse(null);
    }

    private EtaSearchResponseDTO.ETAs findMatchingEta(EtaSearchResponseDTO eta, SuggestedServiceTypeOptionNameDTO s) {
        return eta.getEtas().stream()
                .filter(e -> matchesService(e.getService(), s))
                .findFirst()
                .orElse(null);
    }

    private List<AvailablePromoRulesDTO> extractMatchingPromoRules(PromoSearchResponseDTO promo, SuggestedServiceTypeOptionNameDTO s) {
        if (promo == null || promo.getServiceWiseRules() == null) {
            return Collections.emptyList();
        }

        return promo.getServiceWiseRules().stream()
                .filter(rule -> matchesService(rule.getService(), s))
                .flatMap(rule -> rule.getAvailablePromoRules().stream())
                .toList();
    }

    private boolean matchesService(ServiceCriteriaDTO service, SuggestedServiceTypeOptionNameDTO s) {
        return (service.getServiceType() == null || service.getServiceType() == s.getServiceType())
                && (service.getServiceOption() == null || service.getServiceOption() == s.getServiceOption())
                && (service.getBookingType() == null || service.getBookingType() == s.getBookingType())
                && (service.getServiceCategory() == null || service.getServiceCategory() == s.getServiceCategory())
                && (service.getTripType() == null || service.getTripType() == s.getTripType())
                && (service.getScheduleType() == null || service.getScheduleType() == s.getScheduleType());
    }

    private void buildBaseServiceDetails(
            TripSearchResponseDTO.Services service,
            SuggestedServiceTypeOptionNameDTO s,
            EtaSearchResponseDTO.ETAs eta,
            FareSearchResponseDTO.FareEstimate fare,
            List<AvailablePromoRulesDTO> promoRules) {

        // Service structure
        service.setService(ServiceCriteriaDTO.builder()
                .serviceType(s.getServiceType())
                .serviceOption(s.getServiceOption())
                .bookingType(s.getBookingType())
                .serviceCategory(s.getServiceCategory())
                .tripType(s.getTripType())
                .scheduleType(s.getScheduleType())
                .build());

        service.setSeatCapacity(String.valueOf(s.getServiceType().getSeatCapacity()));
        service.setDisplayName(s.getDisplayName());
        service.setDescription("Standard ride");
        service.setTag(
                (eta != null && Boolean.TRUE.equals(eta.getFaster()))
                        ? List.of("Faster")
                        : Collections.emptyList()
        );

        // ETA
        if (eta != null) {
            service.setEta(TripSearchResponseDTO.ETA.builder()
                    .pickUpEta(eta.getPickUpEta())
                    .dropOffEta(eta.getDropOffEta())
                    .pickUpDistance(eta.getPickUpDistance())
                    .dropOffDistance(eta.getDropOffDistance())
                    .dropOffDistanceKm(eta.getDropOffDistanceKm())
                    .routeSegments(eta.getRouteSegments())
                    .build());
        }

        // Fare
        if (fare != null) {
            double suggested = Math.ceil(fare.getSuggestedFare());
            double actual = Math.ceil(fare.getActualSuggestedFare());
            service.setFare(TripSearchResponseDTO.Fare.builder()
                    .suggestedFare((int) suggested)
                    .actualSuggestedFare((int) actual)
                    .maxFare((int) Math.ceil(fare.getMaxFare()))
                    .minFare((int) Math.ceil(fare.getMinFare()))
                    .currency(fare.getCurrency())
                    .increaseSteps(fare.getIncreaseSteps())
                    .decreaseSteps(fare.getDecreaseSteps())
                    .companyGet(fare.getCompanyGet())
                    .driverGet(fare.getDriverGet())
                    .appliedPromoCampId(fare.getAppliedPromoCampId())
                    .appliedPromoCode(fare.getAppliedPromoCode())
                    .appliedPromoAmount(fare.getAppliedPromoAmount())
                    .build());
        }

        // Bidding
        service.setBidding(TripSearchResponseDTO.Bidding.builder()
                .biddingAllowed(new Random().nextBoolean())
                .bidStepAmount("10")
                .build());

        // Promos
        service.setAvailablePromoRules(promoRules);
    }

    private double getMaxPromo(List<AvailablePromoRulesDTO> promoRules) {
        return Optional.ofNullable(promoRules).orElse(Collections.emptyList())
                .stream()
                .filter(r -> r.getDiscountRuleDto() != null)
                .mapToDouble(r -> r.getDiscountRuleDto().getDiscountValue())
                .max()
                .orElse(0.0);
    }

    private boolean isAdminBoosted(List<ServiceConfigurationResponseDTO> configs, SuggestedServiceTypeOptionNameDTO s) {
        return configs.stream().anyMatch(config ->
                config.getServiceType() == s.getServiceType()
                        && config.getServiceOption() == s.getServiceOption()
                        && config.getBookingType() == s.getBookingType()
                        && config.getServiceCategory() == s.getServiceCategory()
                        && config.getTripType() == s.getTripType()
                        && config.getScheduleType() == s.getScheduleType());
    }

    private void populateZoneInfo(TripSearchRequestDTO request, ZoneInfoDTO zoneInfo, String token) {
        final String method = "getZoneInfo";
        try {
            log.info("{}::{} - Fetching zone info for tripSearchId={}", CLASS_NAME, method, request.getTripSearchId());

            zoneInfo.setSourceLocation(getZoneInfoWithOrder(request.getSourceLocation(), token));
            zoneInfo.setPickup(getZoneInfoWithOrder(request.getPickup(), token));
            zoneInfo.setDrop(getZoneInfoWithOrder(request.getDrop(), token));
            zoneInfo.setDestination(getZoneInfoWithOrder(request.getDestination(), token));

            if (request.getStoppages() != null && !request.getStoppages().isEmpty()) {
                List<ZoneCityCountryResponseWithOrderDTO> stoppages = new ArrayList<>();
                for (LocationDTO stoppage : request.getStoppages()) {
                    stoppages.add(getZoneInfoWithOrder(stoppage, token));
                }
                zoneInfo.setStoppages(stoppages);
            }

            log.info("{}::{} - Zone info fetched successfully for tripSearchId={}", CLASS_NAME, method, request.getTripSearchId());
        } catch (Exception e) {
            log.error("{}::{} - Failed to fetch zone info for tripSearchId={}", CLASS_NAME, method, request.getTripSearchId(), e);
            //TODO: Handle zone info fetch failure gracefully
        }
    }

    private ZoneCityCountryResponseWithOrderDTO getZoneInfoWithOrder(
            LocationDTO location, String token) {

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

    @Async("taskExecutor")
    protected void publishTripSearchToKafka(String userId, TripSearchRequestDTO request, TripTypeRequestDTO tripTypeRequest, String token) {

        final String method = "publishTripSearchToKafka";
        List<CityResponseDTO> cityResponse;
        try {
            log.info("{}::{} - Fetching city code and name", CLASS_NAME, method);
            cityResponse = locationService.getCityCodeAndName(tripTypeRequest, token);
        } catch (Exception e) {
            log.error("{}::{} - Failed to fetch city code and name", CLASS_NAME, method, e);
            throw new TripProcessingException(
                    FAILED_TO_FETCH_CITY_NAME_ERROR.getStatusCode(),
                    FAILED_TO_FETCH_CITY_NAME_ERROR.getMessage());
        }

        TripSearchKafkaMessageDTO message = TripSearchKafkaMessageConverter.convertToKafkaMessage(request, cityResponse);

        try {
            tripFinderSearchRequestPublisher.publish(userId, message);
            log.info("{}::{} - Published tripSearch request to Kafka. tripSearchId={}", CLASS_NAME, method, request.getTripSearchId());
        } catch (Exception e) {
            log.error("{}::{} - Failed to publish tripSearch request to Kafka. tripSearchId={}", CLASS_NAME, method, request.getTripSearchId(), e);
        }
    }

    public void saveTripSearchRequest(TripSearchRequestDTO request) {
        TripSearchRequest entity = TripSearchRequestConverter.toEntity(request);
        try {
            tripSearchRequestRepository.save(entity);
            log.info("TripSearch saved asynchronously: {}", entity.getTripSearchId());
        } catch (Exception e) {
            log.info("Failed to save TripSearch: {}", e.getMessage());
        }
    }

    public void saveTripSearchResponse(TripSearchResponseDTO response) {
        TripSearchResponse entity = TripSearchResponseConverter.toEntity(response);
        try {
            tripSearchResponseRepository.save(entity);
            log.info("TripSearchResponse saved asynchronously: {}", response.getTripSearchId());
        } catch (Exception e) {
            log.error("Failed to save TripSearchResponse: {}", e.getMessage(), e);
        }
    }


    private void validateAvailability(ServiceType selectedServiceType, TripSearchRequestDTO request) {
        if (selectedServiceType != null) {
            boolean available = locationService.isServiceAvailable(request);

            if (!available && new Random().nextBoolean()) {
                throw new NotFoundException(
                        SERVICE_NOT_AVAILABLE_ERROR.getStatusCode(),
                        SERVICE_NOT_AVAILABLE_ERROR.getMessage());
            }
        }
    }

}