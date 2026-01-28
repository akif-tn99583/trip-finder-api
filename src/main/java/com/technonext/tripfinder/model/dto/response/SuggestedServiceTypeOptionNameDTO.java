package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.*;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SuggestedServiceTypeOptionNameDTO {

    @JsonProperty("service_type")
    private ServiceType serviceType;

    @JsonProperty("service_option")
    private ServiceOption serviceOption;

    @JsonProperty("display_name")
    private String displayName;

    @JsonProperty("schedule_type")
    private ScheduleType scheduleType;

    @JsonProperty("service_category")
    private ServiceCategory serviceCategory;

    @JsonProperty("booking_type")
    private BookingType bookingType;

    @JsonProperty("trip_type")
    private TripType tripType;

    @JsonProperty("suggested_service_name")
    private String suggestedServiceName;

    @JsonProperty("suggested_service_code")
    private String suggestedServiceCode;

}
