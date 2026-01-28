package com.technonext.tripfinder.service.integration.impl;

import com.technonext.tripfinder.model.dto.request.PolylineRequestDTO;
import com.technonext.tripfinder.model.dto.response.ApiResponse;
import com.technonext.tripfinder.model.dto.response.PolylineResponseDTO;
import com.technonext.tripfinder.service.integration.MapService;
import com.technonext.tripfinder.utils.WebClientUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import static com.technonext.tripfinder.constants.Constant.ENDPOINT_POLYLINE;
import static com.technonext.tripfinder.constants.Constant.MAP_SERVICE;

@Service
@RequiredArgsConstructor
public class MapServiceImpl implements MapService {

    private final WebClientUtils webClientUtils;

    @Override
    public PolylineResponseDTO getPolyline(PolylineRequestDTO request, String token) {

        ParameterizedTypeReference<ApiResponse<PolylineResponseDTO>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                MAP_SERVICE,
                ENDPOINT_POLYLINE,
                null,
                null,
                request,
                HttpMethod.POST,
                typeRef,
                token,
                null
        ).getData();
    }

}
