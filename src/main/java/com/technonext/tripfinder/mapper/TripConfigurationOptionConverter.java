package com.technonext.tripfinder.mapper;

import com.technonext.tripfinder.model.dto.response.TripConfigurationOptionDTO;
import com.technonext.tripfinder.model.entity.TripConfiguration;

public class TripConfigurationOptionConverter {

    public static TripConfigurationOptionDTO toDto(TripConfiguration entity) {

        return new TripConfigurationOptionDTO(
                entity.getName(),
                entity.getCode()
        );
    }

}
