package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.request.ServiceCriteriaDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TripSearchResponseDTO implements Serializable {

    @JsonProperty("user_id")
    private String userId;
    @JsonProperty("trip_search_id")
    private UUID tripSearchId;
    @JsonProperty("suggested_service_id")
    private String suggestedServiceId;
    @JsonProperty("suggested_service_name")
    private String suggestedServiceName;
    @JsonProperty("calculate_on_type_only")
    private Boolean calculateOnTypeOnly;
    @JsonProperty("time_unit")
    private String timeUnit;
    @JsonProperty("distance_unit")
    private String distanceUnit;
    @JsonProperty("source_to_pickup_eta_duration")
    private String sourceToPickupEtaDuration;
    @JsonProperty("services")
    private List<Services> services;
    @JsonProperty("status")
    private String status;
    @JsonProperty("service_count")
    private Integer serviceCount;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Services {

        @JsonProperty("service")
        private ServiceCriteriaDTO service;

        @JsonProperty("seat_capacity")
        private String seatCapacity;

        @JsonProperty("display_name")
        private String displayName;

        @JsonProperty("description")
        private String description;

        @JsonProperty("tag")
        private List<String> tag;

        @JsonProperty("eta")
        private ETA eta;

        @JsonProperty("fare")
        private Fare fare;

        @JsonProperty("bidding")
        private Bidding bidding;

        @JsonProperty("available_promo_rules")
        private List<AvailablePromoRulesDTO> availablePromoRules;

        @JsonIgnore
        @Builder.Default
        private Integer frequency = 0;

        @JsonIgnore
        @Builder.Default
        private Double maxPromo = 0.0;

        @JsonIgnore
        @Builder.Default
        private Boolean adminBoast = false;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ETA {

        @JsonProperty("pick_up_eta")
        private Integer pickUpEta;

        @JsonProperty("drop_off_eta")
        private Integer dropOffEta;

        @JsonProperty("pick_up_distance")
        private Double pickUpDistance;

        @JsonProperty("drop_off_distance")
        private Double dropOffDistance;

        @JsonProperty("drop_off_distance_km")
        private Double dropOffDistanceKm;

        @JsonProperty("route_segments")
        private List<RouteSegmentDTO> routeSegments;

    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Fare {

        @JsonProperty("actual_suggested_fare")
        private Integer actualSuggestedFare;

        @JsonProperty("suggested_fare")
        private Integer suggestedFare;

        @JsonProperty("max_fare")
        private Integer maxFare;

        @JsonProperty("min_fare")
        private Integer minFare;

        @JsonProperty("increase_steps")
        private Integer increaseSteps;

        @JsonProperty("decrease_steps")
        private Integer decreaseSteps;

        @JsonProperty("currency")
        private String currency;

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
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Bidding {

        @JsonProperty("bidding_allowed")
        private Boolean biddingAllowed;

        @JsonProperty("bid_step_amount")
        private String bidStepAmount;
    }

}
