package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.LatLng;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DpeRequestDTO {

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("client_trip_request_id")
    private String clientTripRequestId;

    @JsonProperty("trip_search_id")
    private String tripSearchId;

    @JsonProperty("pickup")
    private LatLng pickup;

    @JsonProperty("preferences")
    private List<UserPreferenceDTO> preferences;

    @JsonProperty("drivers")
    private List<Driver> drivers;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Driver {

        @JsonProperty("driver_id")
        private String driverId;

        @JsonProperty("driver_rating")
        private Double driverRating;

        @JsonProperty("assigned_vehicle")
        private VehicleDTO assignedVehicle;

        @JsonProperty("preferred_destinations")
        private DriverPreferredDestinationDTO preferredDestinations;

        @JsonProperty("driver_distance_to_pick_up")
        private Double driverDistanceToPickUp;

        @JsonProperty("driver_time_to_pick_up")
        private Integer driverTimeToPickUp;
    }

}