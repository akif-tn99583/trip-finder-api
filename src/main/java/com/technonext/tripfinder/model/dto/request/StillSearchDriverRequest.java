package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StillSearchDriverRequest {

    @JsonProperty("trip_request_id")
    private String tripRequestId;

    @JsonProperty("session_id")
    private String sessionId;

}
