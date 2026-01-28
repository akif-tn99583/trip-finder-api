package com.technonext.tripfinder.service.internal.impl;


import com.technonext.tripfinder.constants.status_dictionary.CancellationReasonStatusDictionary;
import com.technonext.tripfinder.enam.ParticipantType;
import com.technonext.tripfinder.enam.TripState;
import com.technonext.tripfinder.exception.TripProcessingException;
import com.technonext.tripfinder.model.dto.request.CancellationReasonRequestDTO;
import com.technonext.tripfinder.model.dto.response.CancellationReasonResponseDTO;
import com.technonext.tripfinder.model.entity.CancellationReason;
import com.technonext.tripfinder.repository.CancellationReasonRepository;
import com.technonext.tripfinder.service.internal.CancellationReasonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@RequiredArgsConstructor
@Slf4j
public class CancellationReasonServiceImpl implements CancellationReasonService {

    private final CancellationReasonRepository cancellationReasonRepository;

    // Create New Cancellation Reason
    @Override
    @Transactional
    public CancellationReasonResponseDTO createCancellationReason(CancellationReasonRequestDTO request) {

        if (request.getParticipantType() == ParticipantType.DRIVER && request.getTripState() != TripState.TRIP_TRACK) {
            throw new TripProcessingException(
                    CancellationReasonStatusDictionary.PARTICIPANT_NOT_ALLOWED.getStatusCode(),
                    CancellationReasonStatusDictionary.PARTICIPANT_NOT_ALLOWED.getMessage()
            );
        }

        log.info("Creating new cancellation reason for participantType: {}, trip state: {}",
                request.getParticipantType(), request.getTripState());

        CancellationReason cancellationReason = CancellationReason.builder()
                .reason(request.getReason())
                .participantType(request.getParticipantType())
                .tripState(request.getTripState())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .createdBy(request.getCreatedBy())
                .build();

        CancellationReason savedReason = cancellationReasonRepository.save(cancellationReason);
        log.info("Cancellation reason created with ID: {}", savedReason.getId());

        return mapToResponseDTO(savedReason);
    }

    //Get Cancellation Reasons with Filters
    @Override
    public List<CancellationReasonResponseDTO> getAllCancellationReasons(
            ParticipantType participantType, TripState tripState) {
        log.info("Fetching cancellation reasons with filters - " +
                "participantType: {}, tripState: {}", participantType, tripState);
        List<CancellationReason> reasons = cancellationReasonRepository.findAllWithFilters(participantType, tripState);
        log.info("Found {} cancellation reasons", reasons.size());
        return reasons.stream().map(this::mapToResponseDTO).toList();
    }

    //Get Cancellation Reason by ID
    @Override
    public CancellationReasonResponseDTO getCancellationReasonById(Long id) {
        log.info("Fetching cancellation reason by ID: {}", id);

        CancellationReason cancellationReason = cancellationReasonRepository.findById(id)
                .orElseThrow(() -> new TripProcessingException(
                        CancellationReasonStatusDictionary.DELETE_TRIP_CANCEL_REQUEST_SUCCESS.getStatusCode(),
                        CancellationReasonStatusDictionary.CANCELLATION_REASON_NOT_FOUND.getMessage() + id)
                );

        return mapToResponseDTO(cancellationReason);
    }


    //Update Cancellation Reason
    @Override
    @Transactional
    public CancellationReasonResponseDTO updateCancellationReason(Long id, CancellationReasonRequestDTO request) {
        log.info("Updating cancellation reason with ID: {}", id);

        CancellationReason cancellationReason = cancellationReasonRepository.findById(id)
                .orElseThrow(() -> new TripProcessingException(
                        CancellationReasonStatusDictionary.DELETE_TRIP_CANCEL_REQUEST_SUCCESS.getStatusCode(),
                        CancellationReasonStatusDictionary.CANCELLATION_REASON_NOT_FOUND.getMessage() + id)
                );

        // Update fields
        cancellationReason.setReason(request.getReason());
        cancellationReason.setParticipantType(request.getParticipantType());
        cancellationReason.setTripState(request.getTripState());
        if (request.getIsActive() != null) {
            cancellationReason.setIsActive(request.getIsActive());
        }
        cancellationReason.setUpdatedBy(request.getUpdatedBy());

        CancellationReason updatedReason = cancellationReasonRepository.save(cancellationReason);
        log.info("Cancellation reason updated successfully with ID: {}", id);

        return mapToResponseDTO(updatedReason);
    }

    //Soft Delete Cancellation Reason
    @Override
    public void deleteCancellationReason(Long id) {
        log.info("Soft deleting cancellation reason with ID: {}", id);

        CancellationReason cancellationReason = cancellationReasonRepository.findById(id)
                .orElseThrow(() -> new TripProcessingException(
                        CancellationReasonStatusDictionary.DELETE_TRIP_CANCEL_REQUEST_SUCCESS.getStatusCode(),
                        CancellationReasonStatusDictionary.CANCELLATION_REASON_NOT_FOUND.getMessage() + id)
                );

        // Soft delete by setting is_active to false
        cancellationReason.setIsActive(false);
        cancellationReasonRepository.save(cancellationReason);

        log.info("Cancellation reason soft deleted successfully with ID: {}", id);
    }

    /**
     * Helper method to map entity to response DTO
     */
    private CancellationReasonResponseDTO mapToResponseDTO(CancellationReason cancellationReason) {
        return CancellationReasonResponseDTO.builder()
                .id(cancellationReason.getId())
                .reason(cancellationReason.getReason())
                .participantType(cancellationReason.getParticipantType())
                .tripState(cancellationReason.getTripState())
                .isActive(cancellationReason.getIsActive())
                .createdAt(cancellationReason.getCreatedAt())
                .createdBy(cancellationReason.getCreatedBy())
                .updatedAt(cancellationReason.getUpdatedAt())
                .updatedBy(cancellationReason.getUpdatedBy())
                .build();
    }


}
