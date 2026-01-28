package com.technonext.tripfinder.service.integration;

import com.technonext.tripfinder.model.dto.request.LocationRequestDTO;
import com.technonext.tripfinder.model.dto.request.TripSearchRequestDTO;
import com.technonext.tripfinder.model.dto.request.TripTypeRequestDTO;
import com.technonext.tripfinder.model.dto.request.ZoneCityCountryRequestDTO;
import com.technonext.tripfinder.model.dto.response.*;
import jakarta.validation.Valid;

import java.util.List;

public interface LocationService {
    LocationResponseDTO getZoneCodesAndZoneType(@Valid LocationRequestDTO request);
    List<TripTypeResponseDTO> getTripType(TripTypeRequestDTO request, String token);
    boolean isServiceAvailable(TripSearchRequestDTO request);
    List<CityResponseDTO> getCityCodeAndName(TripTypeRequestDTO tripTypeRequest, String token);
    List<ZoneCityCountryResponseDTO.ZoneCityCountryResponse> getZoneInfo(ZoneCityCountryRequestDTO request, String token);
}
