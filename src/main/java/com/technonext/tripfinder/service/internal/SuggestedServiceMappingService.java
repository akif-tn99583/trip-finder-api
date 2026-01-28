package com.technonext.tripfinder.service.internal;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.model.dto.request.SuggestionTypeOptionRequestDTO;
import com.technonext.tripfinder.model.dto.response.ServiceConfigurationResponseDTO;
import com.technonext.tripfinder.model.dto.response.SuggestedServiceTypeOptionNameDTO;
import com.technonext.tripfinder.model.dto.response.TypeOptionDTO;
import com.technonext.tripfinder.model.entity.SuggestedServiceMapping;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface SuggestedServiceMappingService {

    List<SuggestedServiceTypeOptionNameDTO> getSuggestedServiceTypeOptionName(TripType tripType,
                                                                              BookingType bookingType,
                                                                              ServiceCategory serviceCategory,
                                                                              ScheduleType scheduleType);

    List<TypeOptionDTO> getServiceTypeOption() throws JsonProcessingException;

    SuggestedServiceMapping createSuggestion(SuggestionTypeOptionRequestDTO dto);

    List<ServiceConfigurationResponseDTO> getServiceConfigurations(Boolean isServiceTypeOnly);

    void updateAdminBoostedFlag(ServiceType serviceType, ServiceOption serviceOption, Boolean isAdminBoosted);

    List<SuggestedServiceMapping> search(
            List<ServiceType> serviceType,
            List<ServiceOption> serviceOption,
            List<BookingType> bookingType,
            List<ScheduleType> scheduleType,
            List<ServiceCategory> serviceCategory,
            List<TripType> tripType);

    @Transactional
    Long delete(ServiceType serviceType,
                ServiceOption serviceOption,
                BookingType bookingType,
                ScheduleType scheduleType,
                ServiceCategory serviceCategory,
                TripType tripType);
}
