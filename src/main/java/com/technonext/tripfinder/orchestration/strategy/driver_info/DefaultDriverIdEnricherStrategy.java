package com.technonext.tripfinder.orchestration.strategy.driver_info;

import com.technonext.tripfinder.model.dto.request.DriverDetailsListRequest;
import com.technonext.tripfinder.model.dto.response.DriverInfoResponseDTO;
import com.technonext.tripfinder.model.dto.response.PaginatedResponse;
import com.technonext.tripfinder.service.integration.DriverService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Slf4j
@Primary
@Component
@RequiredArgsConstructor
public class DefaultDriverIdEnricherStrategy implements DriverIdEnricherStrategy {

    private final DriverService driverService;

    @Override
    public List<DriverInfoResponseDTO> enrichAndExtractIds(List<String> driverIds, String token) {
        if (driverIds == null || driverIds.isEmpty()) return Collections.emptyList();
        PaginatedResponse<DriverInfoResponseDTO> infos = driverService.getDriversDetails(
                DriverDetailsListRequest.builder()
                        .driverIds(driverIds)
                        .page(0)
                        .size(50)
                        .includeAssignedVehicle(true)
                        .includePreference(true)
                        .build(), token);
        return infos.getContent();
    }

    @Override
    public List<DriverInfoResponseDTO> enrichAndExtractIdsDummy(List<String> driverIds, String token) {
        List<DriverInfoResponseDTO> allDrivers = driverService.getAllDriverInfo();
        return allDrivers.stream()
                .filter(d -> driverIds.contains(d.getDriverId()))
                .toList();
    }
}