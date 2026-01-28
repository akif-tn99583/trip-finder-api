package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CityResponseDTO {

    @JsonProperty("service_type")
    private ServiceType serviceType;

    @JsonProperty("pickup_city")
    private CityInfo pickupCity;

    @JsonProperty("drop_city")
    private CityInfo dropCity;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class CityInfo {

        private String name;
        private String code;
    }
}

