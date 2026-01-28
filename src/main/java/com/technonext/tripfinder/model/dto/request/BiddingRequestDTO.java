package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.LocationDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BiddingRequestDTO {

    @JsonProperty("service")
    private ServiceCriteriaDTO service;

    @JsonProperty("trip_details")
    private TripDetailsDTO tripDetails;

    @JsonProperty("fare")
    private FareDTO fare;

    @JsonProperty("user")
    private UserDTO user;

    @JsonProperty("drivers")
    private List<BiddingDriverDTO> drivers;

    @JsonProperty("pickup")
    private LocationDTO pickup;

    @JsonProperty("drop")
    private LocationDTO drop;

    @JsonProperty("destination")
    private LocationDTO destination;

    @JsonProperty("stoppages")
    private List<LocationDTO> stoppages;

    @JsonProperty("bidding_config")
    private BiddingConfigDTO biddingConfig;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class TripDetailsDTO {

        @JsonProperty("trip_id")
        private String tripId;

        @JsonProperty("client_trip_request_id")
        private String clientTripRequestId;

        @JsonProperty("trip_search_id")
        private String tripSearchId;

        @JsonProperty("batch_number")
        private String batchNumber;

        @JsonProperty("seat_capacity")
        private String seatCapacity;

        @JsonProperty("display_name")
        private String displayName;

        @JsonProperty("description")
        private String description;

        @JsonProperty("tags")
        private List<String> tags;

        @JsonProperty("bidding_enabled")
        private Boolean biddingEnabled;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class UserDTO {

        @JsonProperty("participant_id")
        private String participantId;

        @JsonProperty("full_name")
        private String fullName;

        @JsonProperty("mobile_number")
        private String mobileNumber;

        @JsonProperty("profile_picture_path")
        private String profilePicturePath;

        @JsonProperty("rating")
        private double rating;

        @JsonProperty("current_latitude")
        private double currentLatitude;

        @JsonProperty("current_longitude")
        private double currentLongitude;

        @JsonProperty("bidding_enabled")
        private boolean biddingEnabled;

        @JsonProperty("user_preference")
        private UserPreferenceDTO userPreference;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class UserPreferenceDTO {
        @JsonProperty("auto_accept")
        private boolean autoAccept;

        @JsonProperty("preferred_fare")
        private double preferredFare;

        @JsonProperty("preferred_fare_currency")
        private String preferredFareCurrency;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class BiddingConfigDTO {
        @JsonProperty("session_timeout_minutes")
        private int sessionTimeoutMinutes;
        @JsonProperty("participant_timeout_seconds")
        private int participantTimeoutSeconds;
        @JsonProperty("max_counter_bids")
        private int maxCounterBids;
    }
}

