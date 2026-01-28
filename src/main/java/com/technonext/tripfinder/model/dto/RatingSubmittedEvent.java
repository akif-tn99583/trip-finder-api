package com.technonext.tripfinder.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.RatingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RatingSubmittedEvent {

    /**
     * Unique identifier of the trip associated with this rating.
     */
    @JsonProperty("trip_id")
    private String tripId;

    @JsonProperty("rating_id")
    private String ratingId;

    /**
     * Identifier of the user who gave the rating.
     */
    @JsonProperty("user_id")
    private String userId;

    /**
     * Identifier of the driver who was rated.
     */
    @JsonProperty("driver_id")
    private String driverId;

    /**
     * Rating value given (e.g., 1–5 stars).
     */
    @JsonProperty("rating_value")
    private Integer ratingValue;

    /**
     * Timestamp when the rating was submitted (ISO-8601).
     */
    @JsonProperty("submitted_at")
    private String submittedAt;

    /**
     * Current rating status.
     */
    @JsonProperty("status")
    private RatingStatus status;
}
