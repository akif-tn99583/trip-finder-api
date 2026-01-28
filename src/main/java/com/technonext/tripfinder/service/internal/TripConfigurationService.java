package com.technonext.tripfinder.service.internal;

import com.technonext.tripfinder.enam.TripConfigurationType;
import com.technonext.tripfinder.model.dto.request.TripConfigurationRequestDTO;
import com.technonext.tripfinder.model.dto.response.TripConfigurationOptionDTO;
import com.technonext.tripfinder.model.dto.response.TripConfigurationResponseDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface TripConfigurationService {
    TripConfigurationResponseDTO createTripConfiguration(TripConfigurationRequestDTO tripConfigurationRequestDTO);

    TripConfigurationResponseDTO getTripConfigurationById(Long id);

    List<TripConfigurationResponseDTO> getTripConfigurationRoots();

    List<TripConfigurationOptionDTO> getTripConfigurationOptions(String name, TripConfigurationType type);

    List<TripConfigurationResponseDTO> search(String name);

    TripConfigurationResponseDTO updateTripConfiguration(Long id, TripConfigurationRequestDTO tripConfigurationRequestDTO);

    void deleteTripConfiguration(Long id);

    void createNestedTripConfigurations(MultipartFile jsonFile);
}

