package com.technonext.tripfinder.service.internal.impl;

import com.technonext.tripfinder.exception.NotFoundException;
import com.technonext.tripfinder.exception.SuggestionServiceProcessException;
import com.technonext.tripfinder.model.dto.SuggestedServicePromoDTO;
import com.technonext.tripfinder.model.dto.SuggestedServiceTypeOptionDTO;
import com.technonext.tripfinder.model.dto.request.PromoSearchRequestDTO;
import com.technonext.tripfinder.model.dto.request.ServiceCriteriaDTO;
import com.technonext.tripfinder.model.dto.request.SuggestedServiceRequestDTO;
import com.technonext.tripfinder.model.dto.response.*;
import com.technonext.tripfinder.model.entity.SuggestedService;
import com.technonext.tripfinder.repository.SuggestedServiceRepository;
import com.technonext.tripfinder.security.util.SecurityUtils;
import com.technonext.tripfinder.service.integration.PromoService;
import com.technonext.tripfinder.service.integration.UserService;
import com.technonext.tripfinder.service.internal.SuggestedServiceMappingService;
import com.technonext.tripfinder.service.internal.SuggestedServiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.technonext.tripfinder.constants.status_dictionary.SuggestionStatusDictionary.SUGGESTED_SERVICE_NOT_FOUND_BY_CODE_ERROR;
import static com.technonext.tripfinder.constants.status_dictionary.SuggestionStatusDictionary.SUGGESTED_SERVICE_NOT_FOUND_BY_ID_ERROR;

@Service
@RequiredArgsConstructor
@Slf4j
public class SuggestedServiceServiceImpl implements SuggestedServiceService {

    private final SuggestedServiceRepository suggestedServiceRepository;
    private final PromoService promoService;
    private final UserService userService;
    private final SuggestedServiceMappingService suggestedServiceMappingService;
    private final SecurityUtils securityUtils;

    @Override
    public SuggestedService create(SuggestedServiceRequestDTO requestDTO) {
        SuggestedService suggestedService = new SuggestedService();
        suggestedService.setSuggestedServiceName(requestDTO.getSuggestedServiceName());
        suggestedService.setSuggestedServiceCode(requestDTO.getSuggestedServiceCode());
        suggestedService.setImageUrl(requestDTO.getIconImage());
        suggestedService.setTripType(requestDTO.getTripType());
        suggestedService.setServiceCategory(requestDTO.getServiceCategory());
        suggestedService.setDeepLink(requestDTO.getDeepLink());
        suggestedService.setAdminBoosted(requestDTO.isAdminBoosted());
        suggestedService.setActive(requestDTO.isActive());
        return suggestedServiceRepository.save(suggestedService);
    }

    @Override
    public SuggestedService update(Integer id, SuggestedServiceRequestDTO requestDTO) {
        SuggestedService suggestedService = suggestedServiceRepository.findById(id)
                .orElseThrow(() -> new SuggestionServiceProcessException(
                        SUGGESTED_SERVICE_NOT_FOUND_BY_ID_ERROR.getStatusCode(),
                        SUGGESTED_SERVICE_NOT_FOUND_BY_ID_ERROR.getMessage()));
        suggestedService.setSuggestedServiceName(requestDTO.getSuggestedServiceName() == null ? suggestedService.getSuggestedServiceName() : requestDTO.getSuggestedServiceName());
        suggestedService.setSuggestedServiceCode(requestDTO.getSuggestedServiceCode() == null ? suggestedService.getSuggestedServiceCode() : requestDTO.getSuggestedServiceCode());
        suggestedService.setImageUrl(requestDTO.getIconImage() == null ? suggestedService.getImageUrl() : requestDTO.getIconImage());
        suggestedService.setTripType(requestDTO.getTripType() == null ? suggestedService.getTripType() : requestDTO.getTripType());
        suggestedService.setServiceCategory(requestDTO.getServiceCategory() == null ? suggestedService.getServiceCategory() : requestDTO.getServiceCategory());
        suggestedService.setDeepLink(requestDTO.getDeepLink() == null ? suggestedService.getDeepLink() : requestDTO.getDeepLink());
        return suggestedServiceRepository.save(suggestedService);
    }

    @Override
    public SuggestedService getById(int id) {
        return suggestedServiceRepository.findById(id)
                .orElseThrow(() -> new SuggestionServiceProcessException(
                        SUGGESTED_SERVICE_NOT_FOUND_BY_ID_ERROR.getStatusCode(),
                        SUGGESTED_SERVICE_NOT_FOUND_BY_ID_ERROR.getMessage()));
    }

    @Override
    public List<SuggestedService> getSuggestedServiceByAdminBoostOrder() {
        return suggestedServiceRepository.findAllByOrderByIsAdminBoostedDesc();
    }

    @Override
    public void delete(int id) {
        suggestedServiceRepository.deleteById(id);
    }

    @Override
    public LinkedHashMap<String, Double> getPromotionBySuggestedServiceId(String userId) {
        List<ServiceCriteriaDTO> serviceClasses = buildServiceClassList();
        String authorizationHeader = securityUtils.getCurrentAccessTokenWithBearerPrefix();
        try {
            PromoSearchResponseDTO promoResponse = fetchPromoData(serviceClasses, userId, authorizationHeader);
            List<PromoDiscountDTO> promoDiscounts = extractPromoDiscounts(promoResponse);
            List<SuggestedServiceTypeOptionDTO> suggestedServices = suggestedServiceRepository.findSuggestedServiceWithOptions();
            List<SuggestedServicePromoDTO> discountLookupMap = mapDiscountsByService(promoDiscounts, suggestedServices);
            Map<String, Double> serviceIdToMaxDiscount = maxDiscountPerSuggestedServiceId(discountLookupMap);
            LinkedHashMap<String, Double> sortedByDiscountDesc = sortByDiscountDescending(serviceIdToMaxDiscount);
            log.info("🪶 Sorted Discount Map: {}", sortedByDiscountDesc);
            return sortedByDiscountDesc;
        } catch (Exception e) {
            return new LinkedHashMap<>();
        }
    }

    @Override
    public List<SuggestedServiceResponseDTO> getSortedSuggestedServices(String userId, double lat, double lng) {

        List<SuggestedService> suggestedServicesByAdminBoostOrder = getSuggestedServiceByAdminBoostOrder();
        LinkedHashMap<String, Double> promotionByServiceId = getPromotionBySuggestedServiceId(userId);
        LinkedHashMap<String, Integer> userPreferenceOrderByServiceId =
                getUserPreferenceBySuggestedServiceId(userId, lat, lng);

        Comparator<SuggestedServiceResponseDTO> suggestedServiceOrderLogic =
                Comparator
                        .comparing(SuggestedServiceResponseDTO::isAdminBoosted)
                        .thenComparing(SuggestedServiceResponseDTO::getPromotion).reversed()
                        .thenComparing(SuggestedServiceResponseDTO::getUserPreferenceOrder);

        Function<SuggestedService, SuggestedServiceResponseDTO> dtoConverterFunction = dto ->
            SuggestedServiceResponseDTO.builder()
                .id(dto.getId())
                .suggestedServiceName(dto.getSuggestedServiceName())
                .suggestedServiceCode(dto.getSuggestedServiceCode())
                .imageUrl(dto.getImageUrl())
                .promotion(promotionByServiceId.getOrDefault(dto.getSuggestedServiceCode(), 0.0))
                .isActive(dto.isActive())
                .deepLink(dto.getDeepLink())
                .tripType(dto.getTripType())
                .serviceCategory(dto.getServiceCategory())
                .userPreferenceOrder(
                    userPreferenceOrderByServiceId
                        .getOrDefault(dto.getSuggestedServiceCode(), Integer.MAX_VALUE)
                )
                .isAdminBoosted(dto.isAdminBoosted())
                .build();

        return suggestedServicesByAdminBoostOrder
                .stream()
                .map(dtoConverterFunction)
                .sorted(suggestedServiceOrderLogic)
                .toList();
    }

    private LinkedHashMap<String, Integer> getUserPreferenceBySuggestedServiceId(
            String userId, double lat, double lng) {
        Map<String, String> pathVariables = Map.of("userId", userId);
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("lat", String.valueOf(lat));
        queryParams.put("lng", String.valueOf(lng));

        try {
            UserPreferenceResponseDTO post = userService.getServicePreferences(pathVariables, queryParams);

            return IntStream.range(0, post.getSuggestedServiceIds().size())
                    .boxed()
                    .collect(Collectors.toMap(
                            i -> post.getSuggestedServiceIds().get(i),
                            i -> i,
                            (a, b) -> a,
                            LinkedHashMap::new
                    ));
        } catch (Exception e) {
            return new LinkedHashMap<>();
        }
    }

    private List<ServiceCriteriaDTO> buildServiceClassList() {
        List<ServiceConfigurationResponseDTO> serviceTypeOption = suggestedServiceMappingService.getServiceConfigurations(null);
        return serviceTypeOption.stream()
                .map(typeOptionDTO ->
                        new ServiceCriteriaDTO(
                                typeOptionDTO.getServiceType(),
                                typeOptionDTO.getServiceOption(),
                                typeOptionDTO.getBookingType(),
                                typeOptionDTO.getServiceCategory(),
                                typeOptionDTO.getTripType(),
                                typeOptionDTO.getScheduleType()))
                .toList();
    }

    private PromoSearchResponseDTO fetchPromoData(List<ServiceCriteriaDTO> serviceClasses, String userId, String authorizationHeader) {
        return promoService.getPromo(PromoSearchRequestDTO.builder()
                .tripSearchId(UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6"))
                .userId(userId)
                .calculateOnTypeOnly(true)
                .services(serviceClasses)
                .zoneInfo(null)
                .build(), authorizationHeader);
    }

    private List<PromoDiscountDTO> extractPromoDiscounts(PromoSearchResponseDTO response) {
        return response.getServiceWiseRules().stream()
                .map(rule -> new PromoDiscountDTO(
                        rule.getService().getServiceType(),
                        rule.getService().getServiceOption(),
                        rule.getAvailablePromoRules().stream()
                                .map(p -> p.getDiscountRuleDto().getDiscountValue())
                                .max(Comparator.naturalOrder())
                                .orElse(0.0)
                ))
                .toList();
    }

    private List<SuggestedServicePromoDTO> mapDiscountsByService(List<PromoDiscountDTO> discounts, List<SuggestedServiceTypeOptionDTO> services) {
        List<SuggestedServicePromoDTO> suggestedServicePromo = new ArrayList<>();
        discounts.stream().filter(dto -> dto.getServiceType() == null && dto.getServiceOption() == null)
                .forEach(dto -> {
                    for (SuggestedServiceTypeOptionDTO svc : services) {
                        suggestedServicePromo.add(new SuggestedServicePromoDTO(svc.getServiceType(), svc.getServiceOption(), svc.getCode(), dto.getDiscountValue()));
                    }
                });
        discounts.stream().filter(dto -> dto.getServiceType() != null && dto.getServiceOption() == null)
                .forEach(dto -> {
                    for (SuggestedServiceTypeOptionDTO svc : services) {
                        if (svc.getServiceType() == dto.getServiceType()) {
                            suggestedServicePromo.add(new SuggestedServicePromoDTO(svc.getServiceType(), svc.getServiceOption(), svc.getCode(), dto.getDiscountValue()));
                        }
                    }
                });
        discounts.stream().filter(dto -> dto.getServiceType() == null && dto.getServiceOption() != null)
                .forEach(dto -> {
                    for (SuggestedServiceTypeOptionDTO svc : services) {
                        if (svc.getServiceOption() == dto.getServiceOption()) {
                            suggestedServicePromo.add(new SuggestedServicePromoDTO(svc.getServiceType(), svc.getServiceOption(), svc.getCode(), dto.getDiscountValue()));
                        }
                    }
                });
        discounts.stream().filter(dto -> dto.getServiceType() != null && dto.getServiceOption() != null)
                .forEach(dto -> {
                    for (SuggestedServiceTypeOptionDTO svc : services) {
                        if (svc.getServiceType() == dto.getServiceType() && svc.getServiceOption() == dto.getServiceOption()) {
                            suggestedServicePromo.add(new SuggestedServicePromoDTO(svc.getServiceType(), svc.getServiceOption(), svc.getCode(), dto.getDiscountValue()));
                        }
                    }
                });
        return suggestedServicePromo;
    }

    private Map<String, Double> maxDiscountPerSuggestedServiceId(List<SuggestedServicePromoDTO> discountMap) {
        return discountMap.stream()
                .collect(Collectors.groupingBy(
                        SuggestedServicePromoDTO::getCode,
                        Collectors.mapping(SuggestedServicePromoDTO::getDiscount, Collectors.reducing(0.0, Double::max))
                ));
    }

    private LinkedHashMap<String, Double> sortByDiscountDescending(Map<String, Double> unsorted) {
        return unsorted.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    @Override
    @Transactional
    public void updateAdminBoostedFlag(String suggestedServiceCode) {
        suggestedServiceRepository.resetAllAdminBoostedFlags();

        SuggestedService bySuggestedServiceCode = getBySuggestedServiceCode(suggestedServiceCode);
        bySuggestedServiceCode.setAdminBoosted(true);

        suggestedServiceRepository.save(bySuggestedServiceCode);
    }

    private SuggestedService getBySuggestedServiceCode(String suggestedServiceCode) {
        return suggestedServiceRepository.findBySuggestedServiceCode(suggestedServiceCode)
                .orElseThrow(() -> new NotFoundException(
                        SUGGESTED_SERVICE_NOT_FOUND_BY_CODE_ERROR.getStatusCode(),
                        SUGGESTED_SERVICE_NOT_FOUND_BY_CODE_ERROR.getMessage()));
    }
}
