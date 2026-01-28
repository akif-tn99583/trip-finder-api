package com.technonext.tripfinder.mapper;

import com.technonext.tripfinder.model.dto.response.TripResponseDTO;
import com.technonext.tripfinder.model.entity.TripResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class TripResponseConverter {

    public static TripResponse toEntity(TripResponseDTO dto, String clientTripRequestId) {
        if (dto == null) {
            log.warn("TripResponseDTO is null, cannot convert to entity.");
            return null;
        }

        return TripResponse.builder()
                .clientTripRequestId(clientTripRequestId)
                .sessionId(dto.getSessionId())
                .status(dto.getStatus())
                .createdAt(dto.getCreatedAt())
                .sessionTimeoutAt(dto.getSessionTimeoutAt())
                .message(dto.getMessage())
                .sessionTimeoutMinutes(dto.getSessionTimeoutMinutes())
                .build();
    }

    public static TripResponseDTO toDto(TripResponse tripResponse) {
        if (tripResponse == null) {
            log.warn("TripResponse is null, cannot convert to dto.");
            return null;
        }

        return TripResponseDTO.builder()
                .sessionId(tripResponse.getSessionId())
                .status(tripResponse.getStatus())
                .createdAt(tripResponse.getCreatedAt())
                .sessionTimeoutAt(tripResponse.getSessionTimeoutAt())
                .message(tripResponse.getMessage())
                .sessionTimeoutMinutes(tripResponse.getSessionTimeoutMinutes())
                .build();
    }
}
