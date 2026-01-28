package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ServiceCategory;
import com.technonext.tripfinder.enam.TripType;
import com.technonext.tripfinder.validator.RequiredField;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SuggestedServiceRequestDTO {

    @RequiredField(message = "Suggested service name is required")
    @JsonProperty("suggested_service_name")
    private String suggestedServiceName;

    @RequiredField(message = "Suggested service code is required")
    @JsonProperty("suggested_service_code")
    private String suggestedServiceCode;

    @RequiredField(message = "Icon image is required")
    @JsonProperty("icon_image")
    private String iconImage;

    @RequiredField(message = "Trip type is required")
    @JsonProperty("trip_type")
    private TripType tripType;

    @RequiredField(message = "Service category is required")
    @JsonProperty("service_category")
    private ServiceCategory serviceCategory;

    @JsonProperty("is_admin_boosted")
    private boolean isAdminBoosted;

    @JsonProperty("is_active")
    private boolean isActive;

    @JsonProperty("deep_link")
    private String deepLink;
}
