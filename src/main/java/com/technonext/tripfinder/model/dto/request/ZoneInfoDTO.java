package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.response.ZoneCityCountryResponseDTO;
import com.technonext.tripfinder.model.dto.response.ZoneCityCountryResponseWithOrderDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ZoneInfoDTO {

    @JsonProperty("source_location")
    private ZoneCityCountryResponseWithOrderDTO sourceLocation;

    @JsonProperty("pickup")
    private ZoneCityCountryResponseWithOrderDTO pickup;

    @JsonProperty("drop")
    private ZoneCityCountryResponseWithOrderDTO drop;

    @JsonProperty("destination")
    private ZoneCityCountryResponseWithOrderDTO destination;

    @JsonProperty("stoppages")
    private List<ZoneCityCountryResponseWithOrderDTO> stoppages;

}
