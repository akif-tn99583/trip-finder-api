package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MapServiceResponseDTO {

    @JsonProperty("origin_address")
    private String originAddress;

    @JsonProperty("destination_address")
    private String destinationAddress;

}
