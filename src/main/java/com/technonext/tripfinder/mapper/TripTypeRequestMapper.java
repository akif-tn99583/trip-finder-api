package com.technonext.tripfinder.mapper;

import com.technonext.tripfinder.model.dto.LatLng;
import com.technonext.tripfinder.model.dto.LocationDTO;
import com.technonext.tripfinder.model.dto.request.TripSearchRequestDTO;
import com.technonext.tripfinder.model.dto.request.TripTypeRequestDTO;

import java.util.List;
import java.util.stream.Collectors;

public class TripTypeRequestMapper {

    public static TripTypeRequestDTO mapToTripTypeRequest(TripSearchRequestDTO request) {
        return new TripTypeRequestDTO(
                toLatLng(request.getSourceLocation()),
                toLatLng(request.getPickup()),
                toLatLng(request.getDrop()),
                toLatLng(request.getDestination()),
                toLatLngList(request.getStoppages())
        );
    }

    private static LatLng toLatLng(LocationDTO dto) {
        if (dto == null) return null;
        return new LatLng(dto.getLatitude(), dto.getLongitude());
    }

    private static List<LatLng> toLatLngList(List<LocationDTO> dtos) {
        if (dtos == null) return null;
        return dtos.stream()
                .map(TripTypeRequestMapper::toLatLng)
                .collect(Collectors.toList());
    }

}
