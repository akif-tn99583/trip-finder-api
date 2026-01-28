package com.technonext.tripfinder.mapper;

import com.technonext.tripfinder.model.dto.request.TripConfigurationRequestDTO;
import com.technonext.tripfinder.model.dto.response.TripConfigurationResponseDTO;
import com.technonext.tripfinder.model.entity.TripConfiguration;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class TripConfigurationConverter {

    public static TripConfiguration toEntity(TripConfigurationRequestDTO dto) {

        TripConfiguration entity = new TripConfiguration(
                null,
                null,
                dto.getName(),
                null,
                dto.getType(),
                dto.getPolicy(),
                dto.getCode()
        );

        if (dto.getParentId() != null) {
            TripConfiguration parent = new TripConfiguration();
            parent.setId(dto.getParentId());
            entity.setParent(parent);
        }

        return entity;
    }

    public static TripConfigurationResponseDTO toResponseDto(TripConfiguration entity) {

        Long parentId = entity.getParent() == null ? null : entity.getParent().getId();

        return new TripConfigurationResponseDTO(
                entity.getId(),
                parentId,
                entity.getName(),
                entity.getType(),
                entity.getCode(),
                entity.getPolicy(),
                convertChildrenToResponseDto(entity)
        );
    }

    private static List<TripConfigurationResponseDTO> convertChildrenToResponseDto(TripConfiguration entity) {
        if (entity.getChildren() == null || entity.getChildren().isEmpty()) {
            return Collections.emptyList();
        }

        return entity.getChildren().stream()
                .map(TripConfigurationConverter::toResponseDto)
                .collect(Collectors.toList());
    }
}
