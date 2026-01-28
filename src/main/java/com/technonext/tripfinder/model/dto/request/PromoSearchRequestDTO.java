package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromoSearchRequestDTO {

    @JsonProperty("trip_search_id")
    private UUID tripSearchId;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("calculate_on_type_only")
    private boolean calculateOnTypeOnly;

    @JsonProperty("zone_info")
    private ZoneInfoDTO zoneInfo;

    @JsonProperty("services")
    private List<ServiceCriteriaDTO> services;

}
