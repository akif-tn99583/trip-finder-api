package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChatSessionRequest {

    @JsonProperty("trip_id")
    private String tripId;
    @JsonProperty("user_a")
    private String userA;
    @JsonProperty("user_b")
    private String userB;
}
