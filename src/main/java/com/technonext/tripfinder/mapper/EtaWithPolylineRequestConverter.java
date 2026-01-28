package com.technonext.tripfinder.mapper;

import com.technonext.tripfinder.model.dto.request.EtaWithPolylineRequestDTO;
import com.technonext.tripfinder.model.dto.request.PolylineRequestDTO;
import com.technonext.tripfinder.model.dto.request.ServiceCriteriaDTO;

import java.util.ArrayList;
import java.util.List;

public class EtaWithPolylineRequestConverter {

    public static EtaWithPolylineRequestDTO toDto(
            PolylineRequestDTO polylineRequest,
            ServiceCriteriaDTO service) {
        if (polylineRequest == null) {
            return null;
        }
        EtaWithPolylineRequestDTO etaWithPolylineRequest = new EtaWithPolylineRequestDTO();
        etaWithPolylineRequest.setOrigin(EtaWithPolylineRequestDTO.Location.builder()
                .latitude(polylineRequest.getOrigin().getLatitude())
                .longitude(polylineRequest.getOrigin().getLongitude())
                .build());
        etaWithPolylineRequest.setDestination(EtaWithPolylineRequestDTO.Location.builder()
                .latitude(polylineRequest.getDestination().getLatitude())
                .longitude(polylineRequest.getDestination().getLongitude())
                .build());
        etaWithPolylineRequest.setMode(polylineRequest.getMode());

        if(polylineRequest.getWaypoints() != null && !polylineRequest.getWaypoints().isEmpty()) {
            List<EtaWithPolylineRequestDTO.Waypoint> waypoints = new ArrayList<>();
            polylineRequest.getWaypoints().forEach(w -> {;
                EtaWithPolylineRequestDTO.Waypoint waypoint = new EtaWithPolylineRequestDTO.Waypoint();
                waypoint.setStoppage(EtaWithPolylineRequestDTO.Location.builder()
                        .latitude(w.getStoppage().getLatitude())
                        .longitude(w.getStoppage().getLongitude())
                        .build());
                waypoint.setWaypointOrder(w.getWaypointOrder());
                waypoints.add(waypoint);
            });
            etaWithPolylineRequest.setWaypoints(waypoints);
        }
        etaWithPolylineRequest.setService(service);

        return etaWithPolylineRequest;
    }
}
