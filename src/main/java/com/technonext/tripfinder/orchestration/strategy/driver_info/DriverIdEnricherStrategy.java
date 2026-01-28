package com.technonext.tripfinder.orchestration.strategy.driver_info;

import com.technonext.tripfinder.model.dto.response.DriverInfoResponseDTO;

import java.util.List;

public interface DriverIdEnricherStrategy {
    List<DriverInfoResponseDTO> enrichAndExtractIds(List<String> driverIds, String token);
    List<DriverInfoResponseDTO> enrichAndExtractIdsDummy(List<String> driverIds, String token);
}