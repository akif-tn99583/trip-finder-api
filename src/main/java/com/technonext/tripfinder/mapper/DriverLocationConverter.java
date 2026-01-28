package com.technonext.tripfinder.mapper;


import com.technonext.tripfinder.model.dto.response.DriverInfoResponseDTO;
import com.technonext.tripfinder.model.dto.response.ParticipantResponseDTO;
import com.technonext.tripfinder.model.entity.DriverLocation;
import com.technonext.tripfinder.model.entity.TripRequest;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class DriverLocationConverter {

    /**
     * Merge currentBatch and driverInfoList into a list of DriverLocationData
     */
    public static List<DriverLocation> buildDriverLocations(
            TripRequest tripRequest,
            List<ParticipantResponseDTO> participants,
            List<DriverInfoResponseDTO> driverInfoList
    ) {
        Map<String, DriverInfoResponseDTO> driverInfoMap = driverInfoList.stream()
                .collect(Collectors.toMap(DriverInfoResponseDTO::getDriverId, d -> d));

        return participants.stream()
                .map(p -> {
                    DriverInfoResponseDTO info = driverInfoMap.get(p.getParticipantId());
                    if (info == null) return null;

                    return DriverLocation.builder()
                            .driverId(p.getParticipantId())
                            .driverName(info.getName())
                            .latitude(p.getLocation().getLatitude())
                            .longitude(p.getLocation().getLongitude())
                            .tripRequest(tripRequest)
                            .assignedVehicle(DriverLocation.VehicleDTO.builder()
                                    .serviceType(info.getAssignedVehicle().getServiceType())
                                    .serviceOption(info.getAssignedVehicle().getServiceOption())
                                    .vehicleName(info.getAssignedVehicle().getName())
                                    .vehicleModel(info.getAssignedVehicle().getModel())
                                    .vehicleBrand(info.getAssignedVehicle().getBrand())
                                    .vehicleYear(info.getAssignedVehicle().getYear())
                                    .vehicleColor(info.getAssignedVehicle().getColor())
                                    .numberPlate(info.getAssignedVehicle().getNumberPlate())
                                    .build())
                            .build();
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}