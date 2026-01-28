package com.technonext.tripfinder.service.integration;

import com.technonext.tripfinder.model.dto.request.CancellationAmountRequestDTO;
import com.technonext.tripfinder.model.dto.request.ChangeDestinationFareRequest;
import com.technonext.tripfinder.model.dto.request.FareSearchRequestDTO;
import com.technonext.tripfinder.model.dto.request.FinalFareRequestDTO;
import com.technonext.tripfinder.model.dto.response.CancellationAmountResponseDTO;
import com.technonext.tripfinder.model.dto.response.ChangeDestinationFareResponse;
import com.technonext.tripfinder.model.dto.response.FareSearchResponseDTO;
import com.technonext.tripfinder.model.dto.response.FinalFareResponseDTO;

public interface FareService {
    FareSearchResponseDTO calculateSearchFare(FareSearchRequestDTO fareSearchRequestDTO, String token);
    FinalFareResponseDTO calculateFinalFare(FinalFareRequestDTO request, String token);

    ChangeDestinationFareResponse calculateChangeDestinationFareDummy(ChangeDestinationFareRequest changeDestinationFareRequest);

    ChangeDestinationFareResponse calculateChangeDestinationFare(ChangeDestinationFareRequest request, String token);

    CancellationAmountResponseDTO calculateCancellationFee(CancellationAmountRequestDTO request, String token);
}

