package com.technonext.tripfinder.mapper;

import com.technonext.tripfinder.model.dto.request.BiddingDriverDTO;
import com.technonext.tripfinder.model.dto.request.BiddingRequestDTO;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.UserDetailsResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class BiddingRequestDtoConverter {

    public static BiddingRequestDTO toDto(TripRequestDTO tripRequest,
                                          UserDetailsResponse user,
                                          List<BiddingDriverDTO> drivers,
                                          Integer sessionTimeoutMinutes) {

        return BiddingRequestDTO.builder()
                .service(tripRequest.getTripDetails().getService())
                .tripDetails(BiddingRequestDTO.TripDetailsDTO.builder()
                        .tripId("1234") //TODO: map real ID
                        .clientTripRequestId(tripRequest.getClientTripRequestId())
                        .tripSearchId(tripRequest.getTripSearchId())
                        .batchNumber("1") //TODO: map real batch
                        .seatCapacity(tripRequest.getTripDetails().getSeatCapacity())
                        .displayName(tripRequest.getTripDetails().getDisplayName())
                        .description(tripRequest.getTripDetails().getDescription())
                        .tags(tripRequest.getTripDetails().getTag())
                        .biddingEnabled(tripRequest.getTripDetails().getBidding().getBiddingAllowed())
                        .build())
                .fare(tripRequest.getTripDetails().getFare())
                .user(BiddingRequestDTO.UserDTO.builder()
                        .participantId(tripRequest.getUserId())
                        .fullName(user.getFullName() != null ? user.getFullName() : "")
                        .mobileNumber(user.getMobileNumber() != null ? user.getMobileNumber() : "")
                        .profilePicturePath(user.getProfilePicturePath())
                        .rating(user.getRating() != null ? user.getRating() : 0.0)
                        .currentLatitude(tripRequest.getPickup().getLatitude())
                        .currentLongitude(tripRequest.getPickup().getLongitude())
                        .biddingEnabled(true) //TODO: map real value
                        .userPreference(BiddingRequestDTO.UserPreferenceDTO.builder()
                                .autoAccept(tripRequest.getAutoAccept())
                                .preferredFare(tripRequest.getTripDetails().getFare().getOfferedFare())
                                .preferredFareCurrency(tripRequest.getTripDetails().getFare().getCurrency())
                                .build())
                        .build())
                .drivers(drivers)
                .pickup(tripRequest.getPickup())
                .drop(tripRequest.getDrop())
                .destination(tripRequest.getDestination())
                .stoppages(tripRequest.getStoppages())
                .biddingConfig(BiddingRequestDTO.BiddingConfigDTO.builder()
                        .sessionTimeoutMinutes(sessionTimeoutMinutes)
                        .participantTimeoutSeconds(30)
                        .maxCounterBids(10)
                        .build())
                .build();
    }
}
