package com.technonext.tripfinder.service.integration;

import com.technonext.tripfinder.model.dto.request.DriverDetailsListRequest;
import com.technonext.tripfinder.model.dto.response.DriverInfoResponseDTO;
import com.technonext.tripfinder.model.dto.response.PaginatedResponse;

import java.util.List;

public interface DriverService {

    DriverInfoResponseDTO getDriverDetails();

    PaginatedResponse<DriverInfoResponseDTO> getDriversDetails(DriverDetailsListRequest driverDetailsListRequest, String authToken);

    List<DriverInfoResponseDTO> getAllDriverInfo();
}
