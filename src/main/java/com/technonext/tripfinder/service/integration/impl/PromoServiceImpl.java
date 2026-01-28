package com.technonext.tripfinder.service.integration.impl;

import com.technonext.tripfinder.model.dto.request.PromoSearchRequestDTO;
import com.technonext.tripfinder.model.dto.response.ApiResponse;
import com.technonext.tripfinder.model.dto.response.PromoSearchResponseDTO;
import com.technonext.tripfinder.service.integration.PromoService;
import com.technonext.tripfinder.utils.WebClientUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import static com.technonext.tripfinder.constants.Constant.ENDPOINT_SEARCH_PROMO;
import static com.technonext.tripfinder.constants.Constant.PROMO_SERVICE;

@Service
@RequiredArgsConstructor
public class PromoServiceImpl implements PromoService {

    private final WebClientUtils webClientUtils;

    @Override
    public PromoSearchResponseDTO getPromo(PromoSearchRequestDTO request, String authorizationHeader) {
        ParameterizedTypeReference<ApiResponse<PromoSearchResponseDTO>> typeRef = new ParameterizedTypeReference<>() {};
        return webClientUtils.request(
                PROMO_SERVICE,
                ENDPOINT_SEARCH_PROMO,
                null,
                null,
                request,
                HttpMethod.POST,
                typeRef,
                authorizationHeader,
                null
        ).getData();
    }
}
