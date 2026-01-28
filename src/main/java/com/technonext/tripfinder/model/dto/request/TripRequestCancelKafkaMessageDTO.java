package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TripRequestCancelKafkaMessageDTO {
//    @JsonProperty("user_id")
//    private String userId;
//    @JsonProperty("trip_request_id")
//    private String tripRequestId;
    @JsonProperty("cancelled_by")
    private String cancelledBy;
    @JsonProperty("reason")
    private String reason;
}
