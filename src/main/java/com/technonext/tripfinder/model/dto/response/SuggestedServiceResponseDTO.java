package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ServiceCategory;
import com.technonext.tripfinder.enam.TripType;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SuggestedServiceResponseDTO {
    private int id;
    private String suggestedServiceName;
    private String suggestedServiceCode;
    private String imageUrl;
    private double promotion;
    @JsonProperty("is_active")
    private boolean isActive;
    private String deepLink;
    private TripType tripType;
    private ServiceCategory serviceCategory;

    @JsonIgnore
    private int userPreferenceOrder;
    @JsonIgnore
    private boolean isAdminBoosted;
}
