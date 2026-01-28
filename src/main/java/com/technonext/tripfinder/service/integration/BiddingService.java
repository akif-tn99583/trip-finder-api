package com.technonext.tripfinder.service.integration;

import com.technonext.tripfinder.model.dto.request.BiddingDriverDTO;
import com.technonext.tripfinder.model.dto.request.BiddingRequestDTO;
import com.technonext.tripfinder.model.dto.response.ActiveBidsResponse;
import com.technonext.tripfinder.model.dto.response.BiddingCancelResponseDTO;
import com.technonext.tripfinder.model.dto.response.BiddingResponseDTO;
import com.technonext.tripfinder.model.dto.response.UserBiddingSessionDetailsResponse;

import java.util.List;


public interface BiddingService {

    BiddingResponseDTO getDummyBiddingResponse(BiddingRequestDTO biddingRequestDTO);

    BiddingResponseDTO createBiddingSession(BiddingRequestDTO biddingRequestDTO);

    String addDriverToBiddingSession(String sessionId, List<BiddingDriverDTO> drivers);

    BiddingCancelResponseDTO cancelBiddingSession(String sessionId, String userId, String reason);

    UserBiddingSessionDetailsResponse getActiveBidForUser(String sessionId, String userId, String token);

    List<ActiveBidsResponse> getActiveBidForDriver(String driverId, String token);
}

