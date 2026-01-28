package com.technonext.tripfinder.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.tripfinder.model.dto.response.AvailablePromoRulesDTO;
import com.technonext.tripfinder.model.dto.response.TripSearchResponseDTO;
import com.technonext.tripfinder.model.entity.TripSearchResponse;
import com.technonext.tripfinder.model.entity.TripSearchResponsePromo;
import com.technonext.tripfinder.model.entity.TripSearchResponseServices;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class TripSearchResponseConverter {

    private static final String SPLIT_CHAR = ",";

    public static TripSearchResponse toEntity(TripSearchResponseDTO dto) {
        if (dto == null) {
            return null;
        }

        TripSearchResponse entity = TripSearchResponse.builder()
                .userId(dto.getUserId())
                .tripSearchId(dto.getTripSearchId())
                .calculateOnTypeOnly(dto.getCalculateOnTypeOnly())
                .timeUnit(dto.getTimeUnit())
                .distanceUnit(dto.getDistanceUnit())
                .sourceToPickupEtaDuration(dto.getSourceToPickupEtaDuration())
                .status(dto.getStatus())
                .serviceCount(dto.getServiceCount())
                .build();

        // Convert services
        if (dto.getServices() != null && !dto.getServices().isEmpty()) {
            List<TripSearchResponseServices> serviceEntities = dto.getServices().stream()
                    .map(serviceDto -> toServiceEntity(serviceDto, entity))
                    .collect(Collectors.toList());
            entity.setServices(serviceEntities);
        }

        return entity;
    }

    public static TripSearchResponseServices toServiceEntity(TripSearchResponseDTO.Services dto, TripSearchResponse parent) {
        if (dto == null) {
            return null;
        }

        TripSearchResponseServices entity = TripSearchResponseServices.builder()
                .tripSearchResponse(parent)
                .seatCapacity(dto.getSeatCapacity())
                .displayName(dto.getDisplayName())
                .description(dto.getDescription())
                .build();

        // Convert tags list to JSON string
        if (dto.getTag() != null && !dto.getTag().isEmpty()) {
            entity.setTags(String.join(SPLIT_CHAR, dto.getTag()));
        }

        if(dto.getService() != null){
            TripSearchResponseServices.ServiceDetailsSearch service = TripSearchResponseServices.ServiceDetailsSearch.builder()
                    .serviceType(dto.getService().getServiceType())
                    .serviceOption(dto.getService().getServiceOption())
                    .bookingType(dto.getService().getBookingType())
                    .serviceCategory(dto.getService().getServiceCategory())
                    .tripType(dto.getService().getTripType())
                    .scheduleType(dto.getService().getScheduleType())
                    .build();
            entity.setService(service);
        }

        // Convert ETA
        if (dto.getEta() != null) {
            TripSearchResponseServices.ETA etaEntity = TripSearchResponseServices.ETA.builder()
                    .pickUpEta(dto.getEta().getPickUpEta())
                    .dropOffEta(dto.getEta().getDropOffEta())
                    .pickUpDistance(dto.getEta().getPickUpDistance())
                    .dropOffDistance(dto.getEta().getDropOffDistance())
                    .dropOffDistanceKm(dto.getEta().getDropOffDistanceKm())
                    .build();

            // Convert route segments to JSON string
            if (dto.getEta().getRouteSegments() != null && !dto.getEta().getRouteSegments().isEmpty()) {
                try {
                    ObjectMapper objectMapper = new ObjectMapper();
                    etaEntity.setRouteSegments(objectMapper.writeValueAsString(dto.getEta().getRouteSegments()));
                } catch (JsonProcessingException e) {
                    log.error("Error converting route segments to JSON: {}", e.getMessage());
                    etaEntity.setRouteSegments(null);
                }
            }

            entity.setEta(etaEntity);
        }

        // Convert Fare
        if (dto.getFare() != null) {
            TripSearchResponseServices.Fare fareEntity = TripSearchResponseServices.Fare.builder()
                    .actualSuggestedFare(dto.getFare().getActualSuggestedFare())
                    .suggestedFare(dto.getFare().getSuggestedFare())
                    .maxFare(dto.getFare().getMaxFare())
                    .minFare(dto.getFare().getMinFare())
                    .increaseSteps(dto.getFare().getIncreaseSteps())
                    .decreaseSteps(dto.getFare().getDecreaseSteps())
                    .currency(dto.getFare().getCurrency())
                    .companyGet(dto.getFare().getCompanyGet())
                    .driverGet(dto.getFare().getDriverGet())
                    .appliedPromoCampId(dto.getFare().getAppliedPromoCampId())
                    .appliedPromoCode(dto.getFare().getAppliedPromoCode())
                    .appliedPromoAmount(dto.getFare().getAppliedPromoAmount())
                    .build();

            entity.setFare(fareEntity);
        }

        // Convert Bidding
        if (dto.getBidding() != null) {
            TripSearchResponseServices.Bidding biddingEntity = TripSearchResponseServices.Bidding.builder()
                    .biddingAllowed(dto.getBidding().getBiddingAllowed())
                    .bidStepAmount(dto.getBidding().getBidStepAmount())
                    .build();

            entity.setBidding(biddingEntity);
        }

        // Store promo campaign ID if available
//        if (dto.getAvailablePromoRules() != null && !dto.getAvailablePromoRules().isEmpty()) {
//
//            String campaignIds = dto.getAvailablePromoRules().stream()
//                    .map(AvailablePromoRulesDTO::getCampaignId)
//                    .collect(Collectors.joining(SPLIT_CHAR));
//            entity.setPromoCampaignIds(campaignIds);
//        }

        if (dto.getAvailablePromoRules() != null && !dto.getAvailablePromoRules().isEmpty()) {
            List<TripSearchResponsePromo> serviceEntities = dto.getAvailablePromoRules().stream()
                    .map(serviceDto -> toPromoEntity(serviceDto, entity))
                    .collect(Collectors.toList());
            entity.setServices(serviceEntities);
        }

        return entity;
    }

    public static TripSearchResponsePromo toPromoEntity(AvailablePromoRulesDTO dto, TripSearchResponseServices parent) {
        if (dto == null) {
            return null;
        }

        return TripSearchResponsePromo.builder()
                .tripSearchResponseServices(parent)
                .campaignId(dto.getCampaignId())
                .campaignName(dto.getCampaignName())
                .promoCode(dto.getPromoCode())
                .promoType(dto.getPromoType())
                .discountDisplay(dto.getDiscountDisplay())
                .build();
    }


}
