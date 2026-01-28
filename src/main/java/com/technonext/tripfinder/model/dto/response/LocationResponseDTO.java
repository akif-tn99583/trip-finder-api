package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LocationResponseDTO {

    @JsonProperty("zone_type")
    private String zoneType;

    @JsonProperty("zone_code")
    private List<String> zoneCode;
}
