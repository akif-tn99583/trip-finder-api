package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ServiceOption;
import com.technonext.tripfinder.enam.ServiceType;
import com.technonext.tripfinder.model.dto.LatLng;
import com.technonext.tripfinder.model.dto.request.DriverPreferredDestinationDTO;
import com.technonext.tripfinder.model.dto.request.UserPreferenceDTO;
import com.technonext.tripfinder.model.dto.request.VehicleDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DpeResponseDTO {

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

    @JsonProperty("allowed_drivers")
    private List<DriverResult> allowedDrivers;

    @JsonProperty("rejected_drivers")
    private List<DriverResult> rejectedDrivers;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ExcludedVehicle {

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
        private int year;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class DriverResult {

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

        @JsonProperty("order")
        private Integer order;

        @JsonProperty("score")
        private Double score;

        @JsonProperty("reason")
        private String reason;
    }

}