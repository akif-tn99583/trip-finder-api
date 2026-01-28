package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserBiddingSessionDetailsResponse {

    @JsonProperty("session_id")
    private String sessionId;

    @JsonProperty("status")
    private String status;

    @JsonProperty("session_timeout_at")
    private Instant sessionTimeoutAt;

    @JsonProperty("auto_accept_enabled")
    private Boolean autoAcceptEnabled;

    @JsonProperty("auto_accept_price")
    private BigDecimal autoAcceptPrice;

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

    @JsonProperty("trip_details")
    private TripDetails tripDetails;

    @JsonProperty("pickup")
    private Location pickup;

    @JsonProperty("destination")
    private Location destination;

    @JsonProperty("stoppages")
    private List<Location> stoppages;

    @JsonProperty("user")
    private User user;

    @JsonProperty("drivers")
    private List<Driver> drivers;

    @JsonProperty("bids")
    private List<BidDetails> bids;

    @JsonProperty("selected_driver_id")
    private String selectedDriverId;

    @JsonProperty("final_agreed_fare")
    private BigDecimal finalAgreedFare;

    @JsonProperty("selection_method")
    private String selectionMethod;

    // ---------- Nested DTOs ----------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TripDetails {

        @JsonProperty("trip_id")
        private String tripId;

        @JsonProperty("client_trip_request_id")
        private String clientTripRequestId;

        @JsonProperty("trip_search_id")
        private String tripSearchId;

        @JsonProperty("seat_capacity")
        private String seatCapacity;

        @JsonProperty("display_name")
        private String displayName;

        @JsonProperty("description")
        private String description;

        @JsonProperty("tags")
        private List<String> tags;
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
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Driver {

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

        @JsonProperty("current_latitude")
        private Double currentLatitude;

        @JsonProperty("current_longitude")
        private Double currentLongitude;

        @JsonProperty("total_ride")
        private String totalRide;

        @JsonProperty("assigned_vehicle")
        private Vehicle assignedVehicle;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BidDetails {

        @JsonProperty("bid_id")
        private String bidId;

        @JsonProperty("from_participant_id")
        private String fromParticipantId;

        @JsonProperty("to_participant_id")
        private String toParticipantId;

        @JsonProperty("amount")
        private BigDecimal amount;

        @JsonProperty("message")
        private String message;

        @JsonProperty("status")
        private String status;

        @JsonProperty("estimated_arrival_minutes")
        private Integer estimatedArrivalMinutes;

        @JsonProperty("created_at")
        private Instant createdAt;

        @JsonProperty("from_participant_name")
        private String fromParticipantName;

        @JsonProperty("distance_to_pick_up")
        private Double distanceToPickUp;

        @JsonProperty("time_to_pick_up")
        private Integer timeToPickUp;

        @JsonProperty("pick_up_to_drop_off_distance")
        private Double pickUpToDropOffDistance;

        @JsonProperty("pick_up_to_drop_off_time")
        private Integer pickUpToDropOffTime;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Vehicle {

        @JsonProperty("service_type")
        private String serviceType;

        @JsonProperty("service_option")
        private String serviceOption;

        @JsonProperty("name")
        private String name;

        @JsonProperty("model")
        private String model;

        @JsonProperty("brand")
        private String brand;

        @JsonProperty("year")
        private Integer year;

        @JsonProperty("color")
        private String color;

        @JsonProperty("number_plate")
        private String numberPlate;
    }

}
