package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverDetailsListRequest {

    @NotEmpty(message = "Driver IDs list cannot be empty")
    @JsonProperty("driver_ids")
    private List<String> driverIds;

    @Builder.Default
    @Min(value = 0, message = "Page number must be 0 or greater")
    private Integer page = 0;

    @Builder.Default
    @Min(value = 1, message = "Page size must be 1 or greater")
    private Integer size = 10;

    @Builder.Default
    @JsonProperty("include_assigned_vehicle")
    private Boolean includeAssignedVehicle = false;

    @Builder.Default
    @JsonProperty("include_preference")
    private Boolean includePreference = false;
}
