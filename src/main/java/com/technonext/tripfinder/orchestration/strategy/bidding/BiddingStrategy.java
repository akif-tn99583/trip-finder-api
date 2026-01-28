package com.technonext.tripfinder.orchestration.strategy.bidding;

import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.*;

import java.util.List;

public interface BiddingStrategy {
    BiddingResponseDTO getBiddingResponse(
            TripRequestDTO tripRequest,
            DpeResponseDTO prioritized,
            List<DriverInfoResponseDTO> driverInfo,
            EtaResponseDTO eta,
            EtaResponseDTO dropOffEta,
            List<ParticipantResponseDTO> currentBatch,
            UserDetailsResponse user
    );

    void addDriverToBidding(List<DriverInfoResponseDTO> driverInfo,
                                   DpeResponseDTO prioritized,
                                   List<ParticipantResponseDTO> currentBatch,
                                   EtaResponseDTO eta,
                                   EtaResponseDTO dropOffEta,
                                   String sessionId);
}

