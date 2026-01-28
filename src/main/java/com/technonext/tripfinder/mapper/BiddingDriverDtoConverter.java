package com.technonext.tripfinder.mapper;

import com.technonext.tripfinder.model.dto.request.BiddingDriverDTO;
import com.technonext.tripfinder.model.dto.request.BiddingRequestDTO;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.DriverInfoResponseDTO;
import com.technonext.tripfinder.model.dto.response.EtaResponseDTO;
import com.technonext.tripfinder.model.dto.response.ParticipantResponseDTO;
import com.technonext.tripfinder.model.dto.response.UserDetailsResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class BiddingDriverDtoConverter {

    public static BiddingDriverDTO toDto(DriverInfoResponseDTO driverInfo,
                                         ParticipantResponseDTO participant,
                                         EtaResponseDTO.PickUpEta driverEta,
                                         EtaResponseDTO.PickUpEta dropEta) {

        return BiddingDriverDTO.builder()
                .participantId(driverInfo.getDriverId())
                .fullName(driverInfo.getName())
                .mobileNumber(driverInfo.getMobileNumber())
                .profilePicturePath(driverInfo.getProfilePicturePath())
                .rating(driverInfo.getRating())
                .currentLatitude(participant.getLocation().getLatitude())
                .currentLongitude(participant.getLocation().getLongitude())
                .biddingEnabled(true) //TODO: get from dpe
                .driverDistanceToPickUp(driverEta.getDriverDistanceToPickUp())
                .driverTimeToPickUp(driverEta.getDriverTimeToPickUp())
                .pickUpToDropOffTime(dropEta.getDriverTimeToPickUp())
                .pickUpToDropOffDistance(dropEta.getDriverDistanceToPickUp())
                .totalRide(driverInfo.getTotalRide() != null ? driverInfo.getTotalRide() : "")
                .assignedVehicle(driverInfo.getAssignedVehicle())
                .build();
    }
}
