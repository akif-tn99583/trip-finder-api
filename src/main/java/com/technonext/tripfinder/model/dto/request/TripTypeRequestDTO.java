package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.LatLng;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
public class TripTypeRequestDTO {

    @JsonProperty("source_location")
    private LatLng sourceLocation;

    @JsonProperty("pickup")
    private LatLng pickup;

    @JsonProperty("drop")
    private LatLng drop;

    @JsonProperty("destination")
    private LatLng destination;

    @JsonProperty("stoppages")
    private List<LatLng> stoppages;

}
