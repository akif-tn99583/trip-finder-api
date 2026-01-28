package com.technonext.tripfinder.model.dto.request;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.CancelledBy;
import com.technonext.tripfinder.model.dto.LatLng;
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
public class TripTrackerCancelRequestDTO {

    @JsonProperty("cancelled_by")
    private CancelledBy cancelledBy; // "DRIVER" or "RIDER"

    @JsonProperty("cancellation_reason")
    private String cancellationReason;

    @NotNull(message = "current_location is required")
    @JsonProperty("current_location")
    private LatLng currentLocation;

    @NotNull(message = "pickup_location is required")
    @JsonProperty("pickup_location")
    private LatLng pickupLocation;
}
