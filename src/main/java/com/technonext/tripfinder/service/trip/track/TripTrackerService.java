package com.technonext.tripfinder.service.trip.track;

import com.technonext.tripfinder.model.dto.request.*;
import com.technonext.tripfinder.model.dto.response.DriverStatusEndResponseDTO;
import com.technonext.tripfinder.model.dto.response.TripStatusResponseDTO;
import com.technonext.tripfinder.model.dto.response.UpdateDestinationStoppageResponse;

import java.util.List;

public interface TripTrackerService {
    void tripStatusGoToPickup(DriverStatusRequest request);

    void tripStatusArrived(DriverStatusRequest request);
    DriverStatusEndResponseDTO tripStatusEnd(DriverStatusEndRequest request, String token);
    void tripStatusStart(DriverStatusRequest request);
    void tripStatusStoppages(DriverStatusRequest request);
    List<TripTrackerDTO> tripStatus();
    TripTrackerDTO getTripTrack(String tripId);
    void tripStatusCashCollected(DriverStatusRequest request, String token);
    UpdateDestinationStoppageResponse updateDestinationStoppage(UpdateDestinationStoppageRequest updateDestinationStoppageRequest, String token);
    void confirmDestinationStoppage(ConfirmDestinationStoppageRequest request, String token);
    TripStatusResponseDTO ongoingTripStatus(TripStatusRequestDTO tripStatusRequestDTO);
}
