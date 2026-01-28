package com.technonext.tripfinder.mapper;

import com.technonext.tripfinder.enam.LocationType;
import com.technonext.tripfinder.model.dto.request.DriverStatusEndRequest;
import com.technonext.tripfinder.model.dto.response.DriverStatusEndResponseDTO;
import com.technonext.tripfinder.model.dto.response.FinalFareResponseDTO;
import com.technonext.tripfinder.model.entity.TripTracker;
import com.technonext.tripfinder.model.entity.TripTrackerLocation;
import org.springframework.beans.BeanUtils;

public class DriverStatusEndResponseConverter {

    public static DriverStatusEndResponseDTO toDTO(TripTracker tripTracker , DriverStatusEndRequest request, FinalFareResponseDTO finalFareResponse,
                                                   Integer finalDropOffEta, Double finalDropOffDistance) {

        DriverStatusEndResponseDTO driverStatusEndResponseDTO = new DriverStatusEndResponseDTO();

        FinalFareResponseDTO finalFare = new FinalFareResponseDTO();
        BeanUtils.copyProperties(finalFareResponse, finalFare);
        finalFare.setUser(null);
        driverStatusEndResponseDTO = DriverStatusEndResponseDTO.builder()
                .fare(finalFare)
                .rideSummary(DriverStatusEndResponseDTO.RideSummary.builder()
                        .finalDropOffEta(finalDropOffEta)
                        .finalDropOffDistance(finalDropOffDistance)
                        .pickup(DriverStatusEndResponseDTO.Location.builder()
                                .address(tripTracker.getLocations().stream()
                                        .filter(l -> l.getLocationType().name().equalsIgnoreCase(LocationType.PICKUP.name()))
                                        .findFirst()
                                        .map(TripTrackerLocation::getAddress)
                                        .orElse(null))
                                .geocodeName(tripTracker.getLocations().stream()
                                        .filter(l -> l.getLocationType().name().equalsIgnoreCase(LocationType.PICKUP.name()))
                                        .findFirst()
                                        .map(TripTrackerLocation::getGeocodeName)
                                        .orElse(null))
                                .build())
                        .drop(DriverStatusEndResponseDTO.Location.builder()
                                .address(tripTracker.getLocations().stream()
                                        .filter(l -> l.getLocationType().name().equalsIgnoreCase(LocationType.DROP.name()))
                                        .findFirst()
                                        .map(TripTrackerLocation::getAddress)
                                        .orElse(null))
                                .geocodeName(tripTracker.getLocations().stream()
                                        .filter(l -> l.getLocationType().name().equalsIgnoreCase(LocationType.DROP.name()))
                                        .findFirst()
                                        .map(TripTrackerLocation::getGeocodeName)
                                        .orElse(null))
                                .build())
                        .build())
                .build();

        if(tripTracker.getEta() != null){
            driverStatusEndResponseDTO.setTimeUnit(tripTracker.getEta().getTimeUnit());
            driverStatusEndResponseDTO.setDistanceUnit(tripTracker.getEta().getDistanceUnit());
        }

        return driverStatusEndResponseDTO;
    }

}
