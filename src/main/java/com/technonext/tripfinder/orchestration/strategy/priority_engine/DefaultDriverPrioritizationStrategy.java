package com.technonext.tripfinder.orchestration.strategy.priority_engine;


import com.technonext.tripfinder.model.dto.LatLng;
import com.technonext.tripfinder.model.dto.request.DpeRequestDTO;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.DpeResponseDTO;
import com.technonext.tripfinder.model.dto.response.DriverInfoResponseDTO;
import com.technonext.tripfinder.model.dto.response.EtaResponseDTO;
import com.technonext.tripfinder.model.dto.response.ParticipantResponseDTO;
import com.technonext.tripfinder.service.integration.PriorityEngineService;
import com.technonext.tripfinder.service.trip.request.PermanentBlockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Primary
@Component
@RequiredArgsConstructor
public class DefaultDriverPrioritizationStrategy implements DriverPrioritizationStrategy {

    private final PermanentBlockService permanentBlockService;
    private final PriorityEngineService priorityEngineService;

    @Override
    public DpeResponseDTO rank(
            TripRequestDTO tripRequest,
            List<ParticipantResponseDTO> drivers,
            EtaResponseDTO eta,
            List<DriverInfoResponseDTO> driverInfo
    ) {

        // Step 1: Prioritize drivers
        DpeResponseDTO prioritized = getPrioritizedDriverList(tripRequest, drivers, eta, driverInfo);

        // Step 2: Manage permanent block
        managePermanentBlock(prioritized);

        return prioritized;
    }

    public DpeResponseDTO getPrioritizedDriverList(TripRequestDTO tripRequest , List<ParticipantResponseDTO>  currentBatch ,EtaResponseDTO eta ,List<DriverInfoResponseDTO> driverInfo){
        DpeRequestDTO dpeRequestDTO = DpeRequestDTO.builder()
                .userId(tripRequest.getUserId())
                .clientTripRequestId(tripRequest.getClientTripRequestId())
                .tripSearchId(tripRequest.getTripSearchId())
                .pickup(new LatLng(tripRequest.getPickup().getLatitude(), tripRequest.getPickup().getLongitude()))
                .preferences(tripRequest.getPreferences())
                .drivers(currentBatch.stream().map(p -> {

                    EtaResponseDTO.PickUpEta etaForDriver = eta.getPickUpEtas().stream()
                            .filter(e -> e.getParticipantId().equals(p.getParticipantId()))
                            .findFirst()
                            .orElse(EtaResponseDTO.PickUpEta.builder().build());
                    DriverInfoResponseDTO info = driverInfo.stream()
                            .filter(d -> d.getDriverId().equals(p.getParticipantId()))
                            .findFirst()
                            .orElse(DriverInfoResponseDTO.builder().build());
                    return DpeRequestDTO.Driver.builder()
                            .driverId(info.getDriverId())
                            .driverRating(info.getRating() != null ? info.getRating() : 0.0)
                            .assignedVehicle(info.getAssignedVehicle())
                            .preferredDestinations(info.getPreferredDestinations())
                            .driverDistanceToPickUp(etaForDriver.getDriverDistanceToPickUp())
                            .driverTimeToPickUp(etaForDriver.getDriverTimeToPickUp())
                            .build();
                }).toList())
                .build();
        //return priorityEngineService.prioritizeParticipantsV2(dpeRequestDTO);
        return priorityEngineService.rankDrivers(dpeRequestDTO);
    }

    private void managePermanentBlock(DpeResponseDTO prioritized) {
        if (prioritized == null
                || prioritized.getRejectedDrivers() == null
                || prioritized.getRejectedDrivers().isEmpty()) {
            return;
        }

        List<String> rejectedParticipantIds = prioritized.getRejectedDrivers().stream()
                .map(DpeResponseDTO.DriverResult::getDriverId)
                .toList();

        permanentBlockService.addPermanentBlocks(
                prioritized.getClientTripRequestId(),
                rejectedParticipantIds
        );
    }
}
