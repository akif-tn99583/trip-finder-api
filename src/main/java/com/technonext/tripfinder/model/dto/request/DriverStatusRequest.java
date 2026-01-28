package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.DriverTripStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverStatusRequest {

    @NotBlank(message = "trip_id is required")
    @JsonProperty("trip_id")
    private String tripId;

    @NotBlank(message = "driver_id is required")
    @JsonProperty("driver_id")
    private String driverId;

    @NotNull(message = "latitude is required")
    @JsonProperty("latitude")
    private Double latitude;

    @NotNull(message = "longitude is required")
    @JsonProperty("longitude")
    private Double longitude;

    @NotNull(message = "driver trip status is required")
    @JsonProperty("driver_trip_status")
    private DriverTripStatus driverTripStatus;

    @JsonProperty("stoppage_order")
    private Integer stoppageOrder;

}
