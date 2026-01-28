package com.technonext.tripfinder.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.TripResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TripRequestResponseDTO {

    @JsonProperty("trip_request")
    private TripRequestDTO tripRequest;

    @JsonProperty("trip_response")
    private TripResponseDTO tripResponse;

}
