package com.technonext.tripfinder.model.dto.response;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.TripStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TripStatusResponseDTO {

    @JsonProperty("has_ongoing_trip")
    private Boolean hasOngoingTrip;  // true or false
}
