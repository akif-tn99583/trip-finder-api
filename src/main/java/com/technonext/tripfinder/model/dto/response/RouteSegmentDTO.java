package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.LatLng;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RouteSegmentDTO {

    @JsonProperty("start_location")
    private LatLng startLocation;

    @JsonProperty("end_location")
    private LatLng endLocation;

    @JsonProperty("distance_meters")
    private Integer distanceMeters;

}
