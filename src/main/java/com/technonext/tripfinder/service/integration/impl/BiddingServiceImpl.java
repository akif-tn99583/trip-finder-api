package com.technonext.tripfinder.service.integration.impl;

import com.technonext.tripfinder.model.dto.request.BiddingCancelRequestDTO;
import com.technonext.tripfinder.model.dto.request.BiddingDriverDTO;
import com.technonext.tripfinder.model.dto.request.BiddingRequestDTO;
import com.technonext.tripfinder.model.dto.response.*;
import com.technonext.tripfinder.service.integration.BiddingService;
import com.technonext.tripfinder.utils.WebClientUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.technonext.tripfinder.constants.Constant.*;

@Service
@RequiredArgsConstructor
public class BiddingServiceImpl implements BiddingService {

    private final WebClientUtils webClientUtils;

    @Override
    public BiddingResponseDTO getDummyBiddingResponse(BiddingRequestDTO biddingRequestDTO) {
        return BiddingResponseDTO.builder()
                .sessionId("session_abc123")
                .status("ACTIVE")
                .createdAt("2025-08-25T10:30:00Z")
                .sessionTimeoutAt("2025-08-25T11:00:00Z")
                .message("Bidding session created successfully")
                .build();
    }

    @Override
    public BiddingResponseDTO createBiddingSession(BiddingRequestDTO biddingRequestDTO) {

        ParameterizedTypeReference<ApiResponse<BiddingResponseDTO>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                BIDDING_SERVICE,
                CREATE_BIDDING_SESSION,
                null,
                null,
                biddingRequestDTO,
                HttpMethod.POST,
                typeRef,
                null,
                null
        ).getData();
    }

    @Override
    public String addDriverToBiddingSession(String sessionId, List<BiddingDriverDTO> drivers) {

        Map<String, String> pathVariables = new HashMap<>();
        pathVariables.put("sessionId", sessionId);

        ParameterizedTypeReference<ApiResponse<String>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                BIDDING_SERVICE,
                ADD_DRIVER_TO_BIDDING_SESSION,
                pathVariables,
                null,
                drivers,
                HttpMethod.PUT,
                typeRef,
                null,
                null
        ).getMessage();
    }

    @Override
    public BiddingCancelResponseDTO cancelBiddingSession(String sessionId, String userId, String reason) {

        Map<String, String> pathVariables = new HashMap<>();
        pathVariables.put("sessionId", sessionId);
        BiddingCancelRequestDTO biddingCancelRequestDTO = BiddingCancelRequestDTO.builder()
                .cancellationReason(reason)
                .build();
        ParameterizedTypeReference<ApiResponse<BiddingCancelResponseDTO>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                BIDDING_SERVICE,
                TRIP_CANCEL,
                pathVariables,
                null,
                biddingCancelRequestDTO,
                HttpMethod.PUT,
                typeRef,
                null,
                null
        ).getData();
    }

    @Override
    public UserBiddingSessionDetailsResponse getActiveBidForUser(String sessionId, String userId, String token) {

        Map<String, String> pathVariables = new HashMap<>();
        pathVariables.put("sessionId", sessionId);

        Map<String, String> queryParam = new HashMap<>();
        queryParam.put("participant_id", userId);


        ParameterizedTypeReference<ApiResponse<UserBiddingSessionDetailsResponse>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                BIDDING_SERVICE,
                ACTIVE_USER_BID,
                pathVariables,
                queryParam,
                null,
                HttpMethod.GET,
                typeRef,
                token,
                null
        ).getData();
    }

    @Override
    public List<ActiveBidsResponse> getActiveBidForDriver(String driverId, String token) {

        Map<String, String> queryParam = new HashMap<>();
        queryParam.put("participant_id", driverId);


        ParameterizedTypeReference<ApiResponse<List<ActiveBidsResponse>>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                BIDDING_SERVICE,
                ACTIVE_DRIVER_BID,
                null,
                queryParam,
                null,
                HttpMethod.GET,
                typeRef,
                token,
                null
        ).getData();
    }
}

