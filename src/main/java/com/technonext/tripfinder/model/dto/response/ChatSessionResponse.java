package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ChatSessionStatus;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChatSessionResponse {
    @JsonProperty("trip_id")
    private String tripId;
    @JsonProperty("user_a")
    private String userA;
    @JsonProperty("user_b")
    private String userB;
    @JsonProperty("chat_session_status")
    private ChatSessionStatus chatSessionStatus;
    @JsonProperty("created_at")
    private Instant createdAt;
    @JsonProperty("closed_at")
    private Instant closedAt;
}
