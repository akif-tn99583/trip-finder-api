package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FareDTO {

    @JsonProperty("actual_suggested_fare")
    private double actualSuggestedFare;

    @JsonProperty("suggested_fare")
    private double suggestedFare;

    @JsonProperty("offered_fare")
    private double offeredFare;

    @JsonProperty("max_fare")
    private double maxFare;

    @JsonProperty("min_fare")
    private double minFare;

    @JsonProperty("increase_steps")
    private String increaseSteps;

    @JsonProperty("decrease_steps")
    private String decreaseSteps;

    @JsonProperty("currency")
    private String currency;

}