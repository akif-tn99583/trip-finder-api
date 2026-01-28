package com.technonext.tripfinder.orchestration.strategy.eta;

import com.nimbusds.jose.util.Pair;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.EtaResponseDTO;
import com.technonext.tripfinder.model.dto.response.ParticipantResponseDTO;

import java.util.List;

public interface EtaStrategy {
    Pair<EtaResponseDTO, EtaResponseDTO> fetchEtaPair(TripRequestDTO tripRequest, List<ParticipantResponseDTO> drivers);
}