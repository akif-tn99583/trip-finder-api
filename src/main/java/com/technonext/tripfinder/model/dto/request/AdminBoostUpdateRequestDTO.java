package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ServiceOption;
import com.technonext.tripfinder.enam.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminBoostUpdateRequestDTO {

    @JsonProperty("service_type")
    private ServiceType serviceType;

    @JsonProperty("service_option")
    private ServiceOption serviceOption;

    @JsonProperty("is_admin_boosted")
    private boolean isAdminBoosted;
}
