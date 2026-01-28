package com.technonext.tripfinder.model.dto.response;

import com.technonext.tripfinder.enam.*;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SuggestedServiceMappingResponseDTO {

    private Integer id;
    private Integer suggestedServiceId;
    private ServiceType serviceType;
    private ServiceOption serviceOption;
    private BookingType bookingType;
    private ScheduleType scheduleType;
    private ServiceCategory serviceCategory;
    private TripType tripType;
    private String displayName;
    private String description;

}
