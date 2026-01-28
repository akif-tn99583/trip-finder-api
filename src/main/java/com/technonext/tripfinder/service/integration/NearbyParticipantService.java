package com.technonext.tripfinder.service.integration;

import com.technonext.tripfinder.model.dto.request.NearbyParticipantRequestDTO;
import com.technonext.tripfinder.model.dto.response.ApiResponse;
import com.technonext.tripfinder.model.dto.response.ParticipantResponseDTO;

import java.util.List;

public interface NearbyParticipantService {
    ApiResponse<List<ParticipantResponseDTO>> findNearbyDrivers(NearbyParticipantRequestDTO requestDTO , String token);
    List<ParticipantResponseDTO> findNearbyServices(NearbyParticipantRequestDTO request, Integer inc);
}

