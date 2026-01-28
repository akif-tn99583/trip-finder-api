package com.technonext.tripfinder.model.dto.response;

import java.util.List;

public record PreFilterResult(
        List<ParticipantResponseDTO> currentBatch,
        List<DriverInfoResponseDTO> driverInfo
) {}