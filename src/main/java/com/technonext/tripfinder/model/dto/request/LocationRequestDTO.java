package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.LocationDTO;
import com.technonext.tripfinder.validator.RequiredField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

import static com.technonext.tripfinder.constants.Constant.DROP_REQUIRED;
import static com.technonext.tripfinder.constants.Constant.PICKUP_REQUIRED;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocationRequestDTO {

    @JsonProperty("source_location")
    private LocationDTO sourceLocation;

    @RequiredField(message = PICKUP_REQUIRED)
    @JsonProperty("pickup")
    private LocationDTO pickup;

    @RequiredField(message = DROP_REQUIRED)
    @JsonProperty("drop")
    private LocationDTO drop;

    @JsonProperty("destination")
    private LocationDTO destination;

    @JsonProperty("stoppages")
    private List<LocationDTO> stoppages;

}
