package com.technonext.tripfinder.service.trip.request;

import com.technonext.tripfinder.model.dto.response.DriverInfoResponseDTO;
import com.technonext.tripfinder.model.dto.response.ParticipantResponseDTO;
import com.technonext.tripfinder.model.dto.response.PreFilterResult;

import java.util.List;
import java.util.Set;

public interface PermanentBlockService {

    /**
     * Save permanently blocked drivers for a trip.
     */
    void addPermanentBlocks(String tripRequestId, List<String> driverIds);

    /**
     * Get all permanently blocked drivers for a trip.
     */
    Set<String> getPermanentBlockedDrivers(String tripRequestId);

    /**
     * Remove already-blocked drivers from the list.
     */
    List<ParticipantResponseDTO> filterBlockedDrivers(
            String tripRequestId,
            List<ParticipantResponseDTO> drivers
    );

    PreFilterResult preFilterForwardDispatchDrivers(List<ParticipantResponseDTO> currentBatch,
                                                            List<DriverInfoResponseDTO> driverInfo);

    void lockDriversForForwardDispatch(List<ParticipantResponseDTO> drivers,
                                              String tripRequestId);

    boolean exceedsMaxTripCount(DriverInfoResponseDTO driver);

    boolean hasEligibleTripStatus(DriverInfoResponseDTO driver);

    boolean hasForwardDispatchPreference(DriverInfoResponseDTO driver);

}
