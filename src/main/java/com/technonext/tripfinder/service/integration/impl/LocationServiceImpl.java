package com.technonext.tripfinder.service.integration.impl;

import com.technonext.tripfinder.model.dto.request.LocationRequestDTO;
import com.technonext.tripfinder.model.dto.request.TripSearchRequestDTO;
import com.technonext.tripfinder.model.dto.request.TripTypeRequestDTO;
import com.technonext.tripfinder.model.dto.request.ZoneCityCountryRequestDTO;
import com.technonext.tripfinder.model.dto.response.*;
import com.technonext.tripfinder.service.integration.LocationService;
import com.technonext.tripfinder.utils.WebClientUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import static com.technonext.tripfinder.constants.Constant.*;

@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {

    private final WebClientUtils webClientUtils;

    @Override
    public LocationResponseDTO getZoneCodesAndZoneType(LocationRequestDTO request) {
        return LocationResponseDTO.builder().zoneType("").zoneCode(List.of("123","123")).build();
    }

    @Override
    public List<TripTypeResponseDTO> getTripType(TripTypeRequestDTO request, String token) {

        ParameterizedTypeReference<ApiResponse<List<TripTypeResponseDTO>>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                LOCATION_SERVICE,
                ENDPOINT_TRIP_TYPE,
                null,
                null,
                request,
                HttpMethod.POST,
                typeRef,
                token,
                null
        ).getData();
    }

    @Override
    public boolean isServiceAvailable(TripSearchRequestDTO request) {
        // TODO
        return true;
    }

    @Override
    public List<CityResponseDTO> getCityCodeAndName(TripTypeRequestDTO tripTypeRequest, String token) {

        ParameterizedTypeReference<ApiResponse<List<CityResponseDTO>>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                LOCATION_SERVICE,
                ENDPOINT_CITY_CODE_NAME,
                null,
                null,
                tripTypeRequest,
                HttpMethod.POST,
                typeRef,
                token,
                null
        ).getData();
    }

    @Override
    public List<ZoneCityCountryResponseDTO.ZoneCityCountryResponse>  getZoneInfo(ZoneCityCountryRequestDTO requestDTO, String token) {

        ParameterizedTypeReference<ApiResponse<List<ZoneCityCountryResponseDTO.ZoneCityCountryResponse> >> typeRef = new ParameterizedTypeReference<>() {};

        Map<String, String> queryParams = Map.of(
                "latitude", requestDTO.getLatLng().getLatitude().toString(),
                "longitude", requestDTO.getLatLng().getLongitude().toString()
        );

        return webClientUtils.request(
                LOCATION_SERVICE,
                ZONE,
                null,
                queryParams,
                null,
                HttpMethod.GET,
                typeRef,
                token,
                null
        ).getData();
    }
}
