package com.technonext.tripfinder.service.integration.impl;

import com.technonext.tripfinder.model.dto.request.CancellationAmountRequestDTO;
import com.technonext.tripfinder.model.dto.request.ChangeDestinationFareRequest;
import com.technonext.tripfinder.model.dto.request.FareSearchRequestDTO;
import com.technonext.tripfinder.model.dto.request.FinalFareRequestDTO;
import com.technonext.tripfinder.model.dto.response.*;
import com.technonext.tripfinder.service.integration.FareService;
import com.technonext.tripfinder.utils.WebClientUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import static com.technonext.tripfinder.constants.Constant.*;

@Service
@RequiredArgsConstructor
public class FareServiceImpl implements FareService {

    private final WebClientUtils webClientUtils;

    @Override
    public FareSearchResponseDTO calculateSearchFare(FareSearchRequestDTO request, String token) {

        ParameterizedTypeReference<ApiResponse<FareSearchResponseDTO>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                FARE_SERVICE,
                SEARCH_FARE,
                null,
                null,
                request,
                HttpMethod.POST,
                typeRef,
                token,
                null
        ).getData();
    }

    @Override
    public FinalFareResponseDTO calculateFinalFare(FinalFareRequestDTO request, String token) {

        ParameterizedTypeReference<ApiResponse<FinalFareResponseDTO>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                FARE_SERVICE,
                FINAL_FARE,
                null,
                null,
                request,
                HttpMethod.POST,
                typeRef,
                token,
                null
        ).getData();
    }

    @Override
    public ChangeDestinationFareResponse calculateChangeDestinationFareDummy(ChangeDestinationFareRequest changeDestinationFareRequest) {
        return ChangeDestinationFareResponse.builder()
                .tripSearchId(changeDestinationFareRequest.getTripSearchId())
                .tripId(changeDestinationFareRequest.getTripId())
                .service(changeDestinationFareRequest.getService())
                .actualSuggestedFare(355.00)
                .suggestedFare(350.00)
                .currency("BDT")
                .appliedPromoCampId("PROMO-CAMP-789")
                .appliedPromoCode("SAVE10")
                .build();
    }

    @Override
    public ChangeDestinationFareResponse calculateChangeDestinationFare(ChangeDestinationFareRequest request, String token) {

        ParameterizedTypeReference<ApiResponse<ChangeDestinationFareResponse>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                FARE_SERVICE,
                CHANGE_DESTINATION_FARE,
                null,
                null,
                request,
                HttpMethod.POST,
                typeRef,
                token,
                null
        ).getData();
    }

    @Override
    public CancellationAmountResponseDTO calculateCancellationFee(CancellationAmountRequestDTO request, String token) {

        ParameterizedTypeReference<ApiResponse<CancellationAmountResponseDTO>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                FARE_SERVICE,
                CANCELLATION_FEE,
                null,
                null,
                request,
                HttpMethod.POST,
                typeRef,
                token,
                null
        ).getData();
    }

}
