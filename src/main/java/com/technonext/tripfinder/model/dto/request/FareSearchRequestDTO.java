package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.response.AvailablePromoRulesDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FareSearchRequestDTO {

    @JsonProperty("trip_search_id")
    private String tripSearchId;

    @JsonProperty("time_unit")
    private String timeUnit;

    @JsonProperty("distance_unit")
    private String distanceUnit;

    @JsonProperty("calculate_on_type_only")
    private Boolean calculateOnTypeOnly;

    @JsonProperty("is_cancelled")
    private Boolean isCancelled;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("zone_info")
    private ZoneInfoDTO zoneInfo;

    @JsonProperty("services")
    private List<Services> services;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Services {

        @JsonProperty("service")
        private ServiceCriteriaDTO service;

        @JsonProperty("surge_multiplier")
        private Double surgeMultiplier;

        @JsonProperty("pick_up_eta")
        private Integer pickUpEta;

        @JsonProperty("drop_off_eta")
        private Integer dropOffEta;

        @JsonProperty("pick_up_distance")
        private Double pickUpDistance;

        @JsonProperty("drop_off_distance")
        private Double dropOffDistance;

        @JsonProperty("available_promo_rules")
        private List<AvailablePromoRulesDTO> availablePromoRules;
    }

}
