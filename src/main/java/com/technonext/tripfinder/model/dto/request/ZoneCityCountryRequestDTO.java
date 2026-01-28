package com.technonext.tripfinder.model.dto.request;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.LatLng;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ZoneCityCountryRequestDTO {

    @JsonProperty("lat_lng")
    private LatLng latLng;

}
