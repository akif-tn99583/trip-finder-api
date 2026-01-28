package com.technonext.tripfinder.service.trip.track;

import com.technonext.tripfinder.model.dto.request.*;
import com.technonext.tripfinder.model.dto.response.DriverStatusEndResponseDTO;
import com.technonext.tripfinder.model.dto.response.UpdateDestinationStoppageResponse;
import com.technonext.tripfinder.model.entity.TripTracker;

import java.util.List;

public interface TripTrackerCurrentStatusService {
    TripTrackerDTO tripStatusById(UserTripStatusRequestDTO request);
}
