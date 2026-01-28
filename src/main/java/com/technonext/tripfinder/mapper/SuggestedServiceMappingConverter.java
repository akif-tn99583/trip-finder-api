package com.technonext.tripfinder.mapper;

import com.technonext.tripfinder.model.dto.response.SuggestedServiceMappingResponseDTO;
import com.technonext.tripfinder.model.entity.SuggestedServiceMapping;

public class SuggestedServiceMappingConverter {

    public static SuggestedServiceMappingResponseDTO toResponseDto(SuggestedServiceMapping entity) {

        return new SuggestedServiceMappingResponseDTO(
                entity.getId(),
                entity.getSuggestedService().getId(),
                entity.getServiceType(),
                entity.getServiceOption(),
                entity.getBookingType(),
                entity.getScheduleType(),
                entity.getServiceCategory(),
                entity.getTripType(),
                entity.getDisplayName(),
                entity.getDescription()
        );
    }
}
