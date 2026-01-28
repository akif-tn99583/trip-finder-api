package com.technonext.tripfinder.service.integration.impl;

import com.technonext.tripfinder.model.dto.request.DpeRequestDTO;
import com.technonext.tripfinder.model.dto.response.ApiResponse;
import com.technonext.tripfinder.model.dto.response.DpeResponseDTO;
import com.technonext.tripfinder.service.integration.PriorityEngineService;
import com.technonext.tripfinder.utils.WebClientUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.technonext.tripfinder.constants.Constant.DPE_SERVICE;
import static com.technonext.tripfinder.constants.Constant.RANK_DRIVERS;

@Service
@RequiredArgsConstructor
public class PriorityEngineServiceImpl implements PriorityEngineService {
    
    private final WebClientUtils webClientUtils;

    @Override
    public DpeResponseDTO prioritizeParticipantsV2(DpeRequestDTO request) {

        List<DpeRequestDTO.Driver> participants;
        participants = request.getDrivers();

        DpeResponseDTO priorityEngineResponseDTO = new DpeResponseDTO();
        List<DpeResponseDTO.DriverResult> drivers = participants.stream()
                .filter(driver -> {
                    try {
                        long id = Long.parseLong(driver.getDriverId());
                        return id >= 1 && id <= 5;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                })
                .map(p -> {
            DpeResponseDTO.DriverResult priorityEngineResponse = new DpeResponseDTO.DriverResult();
            BeanUtils.copyProperties(p,priorityEngineResponse);
            return priorityEngineResponse;
        }).toList();
        List<DpeResponseDTO.DriverResult> blockedDriver = participants.stream()
                .filter(driver -> {
                    try {
                        long id = Long.parseLong(driver.getDriverId());
                        return id >= 6 && id <= 10;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                })
                .map(p -> {
                    DpeResponseDTO.DriverResult priorityEngineResponse = new DpeResponseDTO.DriverResult();
                    BeanUtils.copyProperties(p,priorityEngineResponse);
                    return priorityEngineResponse;
                }).toList();
        priorityEngineResponseDTO.setAllowedDrivers(drivers);
        priorityEngineResponseDTO.setRejectedDrivers(blockedDriver);
        priorityEngineResponseDTO.setUserId(request.getUserId());
        priorityEngineResponseDTO.setClientTripRequestId(request.getClientTripRequestId());
        priorityEngineResponseDTO.setTripSearchId(request.getTripSearchId());

        return priorityEngineResponseDTO;
    }

    @Override
    public DpeResponseDTO rankDrivers(DpeRequestDTO drivers) {

        ParameterizedTypeReference<ApiResponse<DpeResponseDTO>> typeRef = new ParameterizedTypeReference<>() {};

        return webClientUtils.request(
                DPE_SERVICE,
                RANK_DRIVERS,
                null,
                null,
                drivers,
                HttpMethod.POST,
                typeRef,
                null,
                null
        ).getData();
    }
}
