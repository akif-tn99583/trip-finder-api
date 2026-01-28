package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.model.dto.LocationDTO;
import com.technonext.tripfinder.validator.RequiredField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.technonext.tripfinder.constants.Constant.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TripSearchRequestDTO {

    @JsonIgnore
    private UUID tripSearchId;

    @JsonProperty("user_id")
    private String userId;

    @RequiredField(message = SOURCE_LOCATION_REQUIRED)
    @JsonProperty("source_location")
    private LocationDTO sourceLocation;

    @RequiredField(message = PICKUP_REQUIRED)
    @JsonProperty("pickup")
    private LocationDTO pickup;

    @RequiredField(message = DROP_REQUIRED)
    @JsonProperty("drop")
    private LocationDTO drop;

    @RequiredField(message = DESTINATION_REQUIRED)
    @JsonProperty("destination")
    private LocationDTO destination;

    @JsonProperty("stoppages")
    private List<LocationDTO> stoppages;

    @JsonProperty("description")
    private String description;

    @JsonProperty("trip_details")
    private TripDetails tripDetails;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class TripDetails {

        @JsonProperty("passenger_type")
        private PassengerType passengerType;

        @JsonProperty("pickup_time")
        private Instant pickupTime;

        @Schema(defaultValue = "inner_city")
        @JsonProperty("trip_type")
        private TripType tripType;

        @Schema(defaultValue = "001")
        @JsonProperty("suggested_service_id")
        private String suggestedServiceId;

        @JsonProperty("suggested_service_name")
        private String suggestedServiceName;

        @JsonProperty("service_category")
        private ServiceCategory serviceCategory;

        @Schema(defaultValue = "on_demand")
        @JsonProperty("schedule_type")
        private ScheduleType scheduleType;

        @JsonProperty("booking_type")
        @Schema(defaultValue = "one_way")
        private BookingType bookingType;

    }

}
