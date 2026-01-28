package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.response.AvailablePromoRulesDTO;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChangeDestinationFareRequest {

    @JsonProperty("trip_id")
    private String tripId;

    @JsonProperty("trip_search_id")
    private String tripSearchId;

    @JsonProperty("time_unit")
    private String timeUnit;

    @JsonProperty("distance_unit")
    private String distanceUnit;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("service")
    private ServiceCriteriaDTO service;

    @JsonProperty("surge_multiplier")
    private Double surgeMultiplier;

    @JsonProperty("pickup_eta")
    private Double pickupEta;

    @JsonProperty("pickup_distance")
    private Double pickupDistance;

    @JsonProperty("planned_dropoff_eta")
    private Double plannedDropoffEta;

    @JsonProperty("planned_dropoff_distance")
    private Double plannedDropoffDistance;

    @JsonProperty("completed_duration")
    private Double completedDuration;

    @JsonProperty("completed_distance")
    private Double completedDistance;

    @JsonProperty("new_dropoff_eta")
    private Double newDropoffEta;

    @JsonProperty("new_dropoff_distance")
    private Double newDropoffDistance;

    @JsonProperty("promo_rule")
    private AvailablePromoRulesDTO promoRule;

    @JsonProperty("zone_info")
    private ZoneInfoDTO zoneInfo;

    @JsonProperty("inter_city_district_code")
    private String interCityDistrictCode;
}
