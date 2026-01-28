package com.technonext.tripfinder.orchestration.strategy.bidding;

import com.technonext.tripfinder.cache.service.BiddingResponseCache;
import com.technonext.tripfinder.mapper.BiddingDriverDtoConverter;
import com.technonext.tripfinder.mapper.BiddingRequestDtoConverter;
import com.technonext.tripfinder.model.dto.request.BiddingDriverDTO;
import com.technonext.tripfinder.model.dto.request.BiddingRequestDTO;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.*;
import com.technonext.tripfinder.service.integration.BiddingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Primary
@Component
@RequiredArgsConstructor
public class DefaultBiddingStrategy implements BiddingStrategy {

    private final BiddingService biddingService;
    private final BiddingResponseCache biddingResponseCache;

    @Value("${tripfinder.service.session-timeout-minutes}")
    private Integer sessionTimeoutMinutes;

    @Override
    public BiddingResponseDTO getBiddingResponse(
            TripRequestDTO tripRequest,
            DpeResponseDTO prioritized,
            List<DriverInfoResponseDTO> driverInfo,
            EtaResponseDTO eta,
            EtaResponseDTO dropOffEta,
            List<ParticipantResponseDTO> currentBatch,
            UserDetailsResponse user) {

        // 1. Extract data
        List<String> prioritizedParticipantIds = extractPrioritizedParticipantIds(prioritized);
        Map<String, ParticipantResponseDTO> participantMap = buildParticipantMap(currentBatch);
        Map<String, EtaResponseDTO.PickUpEta> etaMap = buildEtaMap(eta);
        Map<String, EtaResponseDTO.PickUpEta> dropOffEtaMap = buildEtaMap(dropOffEta);

        // 2. Build bidding driver list
        List<BiddingDriverDTO> drivers =
                buildBiddingDrivers(driverInfo, prioritizedParticipantIds, participantMap, etaMap, dropOffEtaMap);

        // 3. Build bidding request
        BiddingRequestDTO biddingRequestDTO =
                BiddingRequestDtoConverter.toDto(tripRequest, user, drivers, sessionTimeoutMinutes);

        // 4. Call bidding service
        BiddingResponseDTO bidding =
                biddingService.createBiddingSession(biddingRequestDTO);

        // 5. Cache the response
        biddingResponseCache.saveBiddingResponse(tripRequest.getClientTripRequestId(), bidding);

        return bidding;
    }

    @Override
    public void addDriverToBidding(List<DriverInfoResponseDTO> driverInfo,
                                   DpeResponseDTO prioritized,
                                   List<ParticipantResponseDTO> currentBatch,
                                   EtaResponseDTO eta,
                                   EtaResponseDTO dropOffEta,
                                   String sessionId) {

        List<String> prioritizedParticipantIds = extractPrioritizedParticipantIds(prioritized);
        Map<String, ParticipantResponseDTO> participantMap = buildParticipantMap(currentBatch);
        Map<String, EtaResponseDTO.PickUpEta> etaMap = buildEtaMap(eta);
        Map<String, EtaResponseDTO.PickUpEta> dropOffEtaMap = buildEtaMap(dropOffEta);

        List<BiddingDriverDTO> drivers = buildBiddingDrivers(driverInfo, prioritizedParticipantIds, participantMap, etaMap, dropOffEtaMap);

        biddingService.addDriverToBiddingSession(sessionId, drivers);
    }

    private List<String> extractPrioritizedParticipantIds(DpeResponseDTO prioritized) {
        return prioritized != null && prioritized.getAllowedDrivers() != null
                ? prioritized.getAllowedDrivers().stream()
                .map(DpeResponseDTO.DriverResult::getDriverId)
                .toList()
                : new ArrayList<>();
    }

    private Map<String, ParticipantResponseDTO> buildParticipantMap(List<ParticipantResponseDTO> participants) {
        return participants.stream()
                .collect(Collectors.toMap(ParticipantResponseDTO::getParticipantId, p -> p));
    }

    private Map<String, EtaResponseDTO.PickUpEta> buildEtaMap(EtaResponseDTO eta) {
        if (eta == null || eta.getPickUpEtas() == null) return Map.of();
        return eta.getPickUpEtas().stream()
                .collect(Collectors.toMap(
                        EtaResponseDTO.PickUpEta::getParticipantId,
                        e -> e,
                        (oldValue, newValue) -> oldValue
                ));
    }

    private List<BiddingDriverDTO> buildBiddingDrivers(List<DriverInfoResponseDTO> driverInfo,
                                                       List<String> prioritizedParticipantIds,
                                                       Map<String, ParticipantResponseDTO> participantMap,
                                                       Map<String, EtaResponseDTO.PickUpEta> etaMap,
                                                       Map<String, EtaResponseDTO.PickUpEta> dropOffEtaMap) {

        return driverInfo.stream()
                .filter(d -> prioritizedParticipantIds.contains(d.getDriverId()))
                .map(d -> {
                    ParticipantResponseDTO participant = participantMap.get(d.getDriverId());
                    EtaResponseDTO.PickUpEta driverEta = etaMap.get(d.getDriverId());
                    EtaResponseDTO.PickUpEta dropEta = dropOffEtaMap.get(d.getDriverId());
                    return BiddingDriverDtoConverter.toDto(d, participant, driverEta, dropEta);
                }).toList();
    }

}
