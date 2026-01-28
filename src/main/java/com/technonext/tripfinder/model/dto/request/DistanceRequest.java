package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.LatLng;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DistanceRequest {

    @NotEmpty(message = "GPS trace cannot be empty")
    @JsonProperty("gps_trace")
    private List<LatLng> gpsTrace;
}
