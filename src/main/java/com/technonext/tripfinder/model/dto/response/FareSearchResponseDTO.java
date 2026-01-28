package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.request.ServiceCriteriaDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FareSearchResponseDTO {

    @JsonProperty("trip_search_id")
    private String tripSearchId;

    @JsonProperty("fare_estimates")
    private List<FareEstimate> fareEstimates;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FareEstimate {

        @JsonProperty("service")
        private ServiceCriteriaDTO service;

        @JsonProperty("actual_suggested_fare")
        private Double actualSuggestedFare;

        @JsonProperty("suggested_fare")
        private Double suggestedFare;

        @JsonProperty("max_fare")
        private Double maxFare;

        @JsonProperty("min_fare")
        private Double minFare;

        @JsonProperty("increase_steps")
        private Integer increaseSteps;

        @JsonProperty("decrease_steps")
        private Integer decreaseSteps;

        @JsonProperty("currency")
        private String currency;

        @JsonProperty("fare_details")
        private FareDetails fareDetails;

        @JsonProperty("surge_multiplier")
        private Double surgeMultiplier;

        @JsonProperty("company_get")
        private BigDecimal companyGet;

        @JsonProperty("driver_get")
        private BigDecimal driverGet;

        @JsonProperty("applied_promo_camp_id")
        private String appliedPromoCampId;

        @JsonProperty("applied_promo_code")
        private String appliedPromoCode;

        @JsonProperty("applied_promo_amount")
        private BigDecimal appliedPromoAmount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FareDetails {

        @JsonProperty("base_fare")
        private Double baseFare;

        @JsonProperty("distance_fare")
        private Double distanceFare;

        @JsonProperty("time_fare")
        private Double timeFare;

        @JsonProperty("safety_coverage_fee")
        private Double safetyCoverageFee;

        @JsonProperty("cancellation_fee")
        private Double cancellationFee;

        @JsonProperty("long_distance_pickup_fee")
        private Double longDistancePickupFee;

        @JsonProperty("schedule_premium")
        private Double schedulePremium;

        @JsonProperty("short_trip_multiplier")
        private Double shortTripMultiplier;

        @JsonProperty("distance_km")
        private Double distanceKm;

        @JsonProperty("time_minutes")
        private Double timeMinutes;

        @JsonProperty("pickup_eta")
        private Integer pickupEta;

        @JsonProperty("drop_off_eta")
        private Integer dropOffEta;

        @JsonProperty("fare_calculation_multipliers")
        private Double fareCalculationMultipliers;

        @JsonProperty("fare_calculation_type")
        private String fareCalculationType;  // "long" or "short"
    }
}
