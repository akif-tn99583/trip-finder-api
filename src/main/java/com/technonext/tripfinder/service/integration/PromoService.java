package com.technonext.tripfinder.service.integration;

import com.technonext.tripfinder.model.dto.request.PromoSearchRequestDTO;
import com.technonext.tripfinder.model.dto.response.PromoSearchResponseDTO;

public interface PromoService {
    PromoSearchResponseDTO getPromo(PromoSearchRequestDTO request, String authorizationHeader);
}
