package com.technonext.tripfinder.model.dto.request;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ScheduleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParticipantStatusRequestDTO {

    @JsonProperty("participant_id")
    private String participantId;

    @JsonProperty("participant_type")
    private String participantType;

    @JsonProperty("accepted_driver_id")
    private String acceptedDriverId;

    @JsonProperty("trip_request_id")
    private String tripRequestId;

    @JsonProperty("status")
    private String status;

    @JsonProperty("final_agreed_fare")
    private Double finalAgreedFare;

}