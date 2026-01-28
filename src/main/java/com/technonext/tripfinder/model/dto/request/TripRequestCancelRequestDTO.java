package com.technonext.tripfinder.model.dto.request;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.CancelledBy;
import com.technonext.tripfinder.model.dto.LatLng;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripRequestCancelRequestDTO {

    @NotNull(message = "trip request id is required")
    @JsonProperty("trip_request_id")
    private String tripRequestId;

    @NotNull(message = "session id is required")
    @JsonProperty("session_id")
    private String sessionId;

    @NotNull(message = "user id is required")
    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("reason")
    private String reason;

}
