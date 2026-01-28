package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.LocationDTO;
import com.technonext.tripfinder.model.dto.response.EtaWithPolylineResponseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ConfirmDestinationStoppageRequest {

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

    @JsonProperty("new_fare")
    private Double newFare;

    @JsonProperty("eta_with_polyline")
    private EtaWithPolylineResponseDTO etaWithPolyline;

    @JsonProperty("service_details")
    private ServiceCriteriaDTO serviceDetails;
}
