package com.technonext.tripfinder.service.integration;

import com.technonext.tripfinder.model.dto.request.PolylineRequestDTO;
import com.technonext.tripfinder.model.dto.response.PolylineResponseDTO;

public interface MapService {
    PolylineResponseDTO getPolyline(PolylineRequestDTO request, String token) ;
}
