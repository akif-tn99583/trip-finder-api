package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.request.ServiceCriteriaDTO;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChangeDestinationFareResponse {

    @JsonProperty("trip_id")
    private String tripId;

    @JsonProperty("trip_search_id")
    private String tripSearchId;

    @JsonProperty("service")
    private ServiceCriteriaDTO service;

    @JsonProperty("actual_suggested_fare")
    private Double actualSuggestedFare;

    @JsonProperty("suggested_fare")
    private Double suggestedFare;

    @JsonProperty("currency")
    private String currency;

    @JsonProperty("applied_promo_camp_id")
    private String appliedPromoCampId;

    @JsonProperty("applied_promo_code")
    private String appliedPromoCode;
}
