package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ForwardDispatchOptOutResponseDTO {

    private boolean success;
    private String message;
    @JsonProperty("driver_id")
    private String driverId;
    @JsonProperty("trip_id")
    private String tripId;

}
