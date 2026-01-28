package com.technonext.tripfinder.service.trip.search;

import com.technonext.tripfinder.model.dto.request.TripSearchRequestDTO;
import com.technonext.tripfinder.model.dto.response.TripSearchResponseDTO;

public interface TripSearchService {
    TripSearchResponseDTO tripSearchProcess(TripSearchRequestDTO request, String token);
}
