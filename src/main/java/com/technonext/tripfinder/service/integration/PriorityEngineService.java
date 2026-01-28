package com.technonext.tripfinder.service.integration;

import com.technonext.tripfinder.model.dto.request.DpeRequestDTO;
import com.technonext.tripfinder.model.dto.response.DpeResponseDTO;

public interface PriorityEngineService {
    DpeResponseDTO prioritizeParticipantsV2(DpeRequestDTO request);
    DpeResponseDTO rankDrivers(DpeRequestDTO drivers);
}
