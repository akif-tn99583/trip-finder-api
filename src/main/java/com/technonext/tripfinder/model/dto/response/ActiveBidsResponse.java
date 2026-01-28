package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActiveBidsResponse {

    @JsonProperty("active_sessions")
    private List<ActiveSession> activeSessions;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ActiveSession {

        @JsonProperty("session_id")
        private String sessionId;

        @JsonProperty("trip_id")
        private String tripId;

        @JsonProperty("session_timeout_at")
        private Instant sessionTimeoutAt;

        @JsonProperty("initial_fare")
        private BigDecimal initialFare;

        @JsonProperty("max_fare")
        private BigDecimal maxFare;

        @JsonProperty("min_fare")
        private BigDecimal minFare;

        @JsonProperty("increase_steps")
        private String increaseSteps;

        @JsonProperty("decrease_steps")
        private String decreaseSteps;

        @JsonProperty("currency")
        private String currency;

        @JsonProperty("pickup")
        private Location pickup;

        @JsonProperty("destination")
        private Location destination;

        @JsonProperty("stoppages")
        private List<Location> stoppages;

        @JsonProperty("user")
        private User user;

        @JsonProperty("current_bid")
        private CurrentBid currentBid;

        @JsonProperty("auto_accept_enabled")
        private boolean autoAcceptEnabled;

        @JsonProperty("auto_accept_price")
        private BigDecimal autoAcceptPrice;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Location {

        @JsonProperty("latitude")
        private Double latitude;

        @JsonProperty("longitude")
        private Double longitude;

        @JsonProperty("address")
        private String address;

        @JsonProperty("stoppage_order")
        private Integer stoppageOrder;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class User {

        @JsonProperty("participant_id")
        private String participantId;

        @JsonProperty("full_name")
        private String fullName;

        @JsonProperty("mobile_number")
        private String mobileNumber;

        @JsonProperty("rating")
        private Double rating;

        @JsonProperty("profile_picture_path")
        private String profilePicturePath;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CurrentBid {

        @JsonProperty("bid_id")
        private String bidId;

        @JsonProperty("amount")
        private BigDecimal amount;

        @JsonProperty("message")
        private String message;

        @JsonProperty("status")
        private String status;

        @JsonProperty("created_at")
        private Instant createdAt;

        @JsonProperty("distance_to_pick_up")
        private Double distanceToPickUp;

        @JsonProperty("time_to_pick_up")
        private Integer timeToPickUp;

        @JsonProperty("pick_up_to_drop_off_distance")
        private Double pickUpToDropOffDistance;

        @JsonProperty("pick_up_to_drop_off_time")
        private Integer pickUpToDropOffTime;
    }

}
