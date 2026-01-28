package com.technonext.tripfinder.service.trip;

import com.technonext.tripfinder.enam.TripStatus;
import com.technonext.tripfinder.model.dto.DriverTripActivityDTO;
import com.technonext.tripfinder.model.dto.IUserTripActivityProjection;
import com.technonext.tripfinder.model.dto.UserTripActivityDTO;
import com.technonext.tripfinder.model.dto.request.TripActivityRequestDTO;
import com.technonext.tripfinder.model.dto.response.*;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TripActivityService {
    UserTripActivityResponseDTO getUserTripActivity(TripActivityRequestDTO request , String token);
    UserTripActivityDTO getUserTripActivityByTripId(String tripId , String token);
    DriverTripActivityResponseDTO getDriverTripActivity(TripActivityRequestDTO request , String token);
    DriverTripActivityDTO getDriverTripActivityByTripId(String tripId , String token);
    List<DriverTripActivitySummeryDTO> getDriverTripsSummery(
            String driverId, TripStatus statuses, String startDate, String endDate
    );
    PaginatedResponse<UserTripActivityProjectionDTO> getUserTripActivitySummery(
            String userId,
            String serviceType,
            String startDate,
            String endDate,
            Pageable pageable);
}
