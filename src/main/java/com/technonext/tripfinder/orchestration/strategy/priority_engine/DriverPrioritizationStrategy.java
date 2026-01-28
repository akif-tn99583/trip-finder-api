package com.technonext.tripfinder.orchestration.strategy.priority_engine;

import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.DpeResponseDTO;
import com.technonext.tripfinder.model.dto.response.DriverInfoResponseDTO;
import com.technonext.tripfinder.model.dto.response.EtaResponseDTO;
import com.technonext.tripfinder.model.dto.response.ParticipantResponseDTO;

import java.util.List;

public interface DriverPrioritizationStrategy {
    DpeResponseDTO rank(
            TripRequestDTO tripRequest,
            List<ParticipantResponseDTO> drivers,
            EtaResponseDTO eta,
            List<DriverInfoResponseDTO> driverInfo
    );
}
