package com.technonext.tripfinder.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantStatusResponseDTO {
    private String tripRequestId;
    private String participantId;
    private String participantType;
    private String status;
    private String message;
}