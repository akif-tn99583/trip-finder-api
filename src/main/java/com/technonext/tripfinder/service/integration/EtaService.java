package com.technonext.tripfinder.service.integration;

import com.technonext.tripfinder.model.dto.request.EtaRequestDTO;
import com.technonext.tripfinder.model.dto.request.EtaSearchRequestDTO;
import com.technonext.tripfinder.model.dto.request.EtaWithPolylineRequestDTO;
import com.technonext.tripfinder.model.dto.response.EtaResponseDTO;
import com.technonext.tripfinder.model.dto.response.EtaSearchResponseDTO;
import com.technonext.tripfinder.model.dto.response.EtaWithPolylineResponseDTO;

public interface EtaService {

    EtaSearchResponseDTO calculateSearchEta(EtaSearchRequestDTO etaSearchRequestDTO);

    EtaResponseDTO calculateRequestEta(EtaRequestDTO etaRequestDTO);
    EtaWithPolylineResponseDTO calculateEtaWithPolyline(EtaWithPolylineRequestDTO etaRequest);
    EtaWithPolylineResponseDTO calculateEtaWithPolylineDummy(EtaWithPolylineRequestDTO etaRequest);

    EtaResponseDTO getDummyEtaResponse(EtaRequestDTO etaRequestDTO);
}
