package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.FlowDirection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CancellationAmountRequestDTO {

    @JsonProperty("trip_id")
    private String tripId;

    @JsonProperty("service_details")
    private CancellationFeeServiceDetails cancellationFeeServiceDetails;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("driver_id")
    private String driverId;

}
