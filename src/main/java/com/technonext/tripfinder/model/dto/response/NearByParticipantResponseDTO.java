package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NearByParticipantResponseDTO {

    @JsonProperty("trip_request_id")
    private String tripRequestId;

    private List<ParticipantResponseDTO> participants;

    @JsonProperty("final_chunk")
    private Boolean finalChunk;

}
