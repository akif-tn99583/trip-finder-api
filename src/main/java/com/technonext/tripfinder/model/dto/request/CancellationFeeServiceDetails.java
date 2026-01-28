package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.*;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancellationFeeServiceDetails {

    @JsonProperty("service_type")
    private ServiceType serviceType;

    @JsonProperty("service_option")
    private ServiceOption serviceOption;

    @JsonProperty("booking_type")
    private BookingType bookingType;

    @JsonProperty("service_category")
    private ServiceCategory serviceCategory;

    @JsonProperty("trip_type")
    private TripType tripType;

    @JsonProperty("schedule_type")
    private ScheduleType scheduleType;

    @JsonProperty("country_code")
    private String countryCode;

    @JsonProperty("city_code")
    private String cityCode;
}
