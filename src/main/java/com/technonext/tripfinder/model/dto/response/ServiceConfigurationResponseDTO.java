package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Represents a combination of service configuration options")
public class ServiceConfigurationResponseDTO {

    @JsonProperty("id")
    @Schema(
            description = "id of the combination",
            example = "1"
    )
    private Integer id;

    @JsonProperty("service_type")
    @Schema(
            description = "Specifies the type of vehicle or transport mode used for the service (e.g., car, bike).",
            implementation = ServiceType.class
    )
    private ServiceType serviceType;

    @JsonProperty("service_option")
    @Schema(
            description = "Defines the service level and vehicle category options (e.g., economy, xl_plus).",
            implementation = ServiceOption.class
    )
    private ServiceOption serviceOption;

    @JsonProperty("booking_type")
    @Schema(
            description = "Defines the pricing and booking model for the service (e.g., body_rent, hourly).",
            implementation = BookingType.class
    )
    private BookingType bookingType;

    @JsonProperty("schedule_type")
    @Schema(
            description = "Determines when the service is available or booked (e.g., on_demand, scheduled).",
            implementation = ScheduleType.class
    )
    private ScheduleType scheduleType;

    @JsonProperty("service_category")
    @Schema(
            description = "Defines the primary category of service being provided (e.g., ride, delivery).",
            implementation = ServiceCategory.class
    )
    private ServiceCategory serviceCategory;

    @JsonProperty("trip_type")
    @Schema(
            description = "Categorizes the geographical scope and nature of the trip (e.g., inner_city, intercity).",
            implementation = TripType.class
    )
    private TripType tripType;
}
