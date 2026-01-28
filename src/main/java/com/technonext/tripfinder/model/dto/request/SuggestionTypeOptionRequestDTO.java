package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Request payload for creating or updating a suggestion type option")
public class SuggestionTypeOptionRequestDTO {

    @JsonProperty("suggested_service_id")
    @Schema(description = "ID of the suggested service", example = "1")
    private int suggestedServiceId;

    @JsonProperty("service_type")
    @Schema(description = "Type of the service", implementation = ServiceType.class)
    private ServiceType serviceType;

    @JsonProperty("service_option")
    @Schema(description = "Option under the service", implementation = ServiceOption.class)
    private ServiceOption serviceOption;

    @JsonProperty("booking_type")
    @Schema(description = "Type of booking", implementation = BookingType.class)
    private BookingType bookingType;

    @JsonProperty("schedule_type")
    @Schema(description = "Scheduling behavior of the service", implementation = ScheduleType.class)
    private ScheduleType scheduleType;

    @JsonProperty("service_category")
    @Schema(description = "Service category information", implementation = ServiceCategory.class)
    private ServiceCategory serviceCategory;

    @JsonProperty("trip_type")
    @Schema(description = "Trip type information", implementation = TripType.class)
    private TripType tripType;

    @JsonProperty("display_name")
    @Schema(description = "Display name for the suggestion type", example = ".")
    private String displayName;

    @Schema(description = "Optional description of the service", example = ".")
    private String description;

    @JsonProperty("is_admin_boosted")
    @Schema(description = "Flag indicating if admin has boosted this suggestion", example = "false")
    private boolean isAdminBoosted;
}
