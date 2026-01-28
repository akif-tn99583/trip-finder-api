package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ServiceType;
import com.technonext.tripfinder.enam.TripType;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
public class TripTypeResponseDTO {

    @JsonProperty("service_type")
    private ServiceType serviceType;   // or enum ServiceType

    @JsonProperty("trip_type")
    private TripType tripType;

    @JsonProperty("is_confirmed")
    private Boolean isConfirmed;
}
