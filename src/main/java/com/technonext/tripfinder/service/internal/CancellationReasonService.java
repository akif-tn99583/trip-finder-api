package com.technonext.tripfinder.service.internal;

import com.technonext.tripfinder.enam.ParticipantType;
import com.technonext.tripfinder.enam.TripState;
import com.technonext.tripfinder.model.dto.request.CancellationReasonRequestDTO;
import com.technonext.tripfinder.model.dto.response.CancellationReasonResponseDTO;

import java.util.List;

public interface CancellationReasonService {

    /**
     * Create a new cancellation reason
     */
    CancellationReasonResponseDTO createCancellationReason(CancellationReasonRequestDTO request);

    /**
     * Get all cancellation reasons with optional filters
     */
    List<CancellationReasonResponseDTO> getAllCancellationReasons(ParticipantType participantType, TripState tripState);

    /**
     * Get cancellation reason by ID
     */
    CancellationReasonResponseDTO getCancellationReasonById(Long id);

    /**
     * Update existing cancellation reason
     */
    CancellationReasonResponseDTO updateCancellationReason(Long id, CancellationReasonRequestDTO request);

    /**
     * Soft delete cancellation reason (set is_active to false)
     */
    void deleteCancellationReason(Long id);

}
