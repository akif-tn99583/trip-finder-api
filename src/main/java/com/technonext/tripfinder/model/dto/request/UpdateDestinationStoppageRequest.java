package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.LocationDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UpdateDestinationStoppageRequest {

    @NotNull
    @NotBlank(message = "trip_id is required")
    @JsonProperty("trip_id")
    private String tripId;

    @JsonProperty("current_location")
    private LocationDTO currentLocation;

    @JsonProperty("drop")
    private LocationDTO drop;

    @JsonProperty("stoppages")
    private List<LocationDTO> stoppages;
}
