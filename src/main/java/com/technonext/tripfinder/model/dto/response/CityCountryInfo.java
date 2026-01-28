package com.technonext.tripfinder.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CityCountryInfo {
    private String cityCode;
    private String countryCode;
}