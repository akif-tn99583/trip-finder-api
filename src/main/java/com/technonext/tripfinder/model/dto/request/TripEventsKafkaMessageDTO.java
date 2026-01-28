package com.technonext.tripfinder.model.dto.request;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.TripStatus;
import com.technonext.tripfinder.model.dto.response.EtaWithPolylineResponseDTO;
import com.technonext.tripfinder.model.dto.response.FinalFareResponseDTO;
import com.technonext.tripfinder.model.dto.response.UserDetailsResponse;
import com.technonext.tripfinder.model.entity.TripTrackerLocation;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TripEventsKafkaMessageDTO {
    @JsonProperty("trip_id")
    private String tripId;
    @JsonProperty("trip_request_id")
    private String tripRequestId;
    @JsonProperty("trip_search_id")
    private String tripSearchId;
    @JsonProperty("user_id")
    private String userId;
    @JsonProperty("driver_id")
    private String driverId;
    @JsonProperty("trip_status")
    private TripStatus tripStatus;
    @JsonProperty("sub_trip_status")
    private String subTripStatus;
    @JsonProperty("stoppage_order")
    private Integer stoppageOrder;
    @JsonProperty("next_stop")
    private Integer nextStop;
    @JsonProperty("pre_waiting_time")
    private Integer preWaitingTime;
    @JsonProperty("routes_name")
    private List<RouteNameDTO> routesName;
    @JsonProperty("eta")
    private ETA eta;
    @JsonProperty("eta_with_polyline")
    private EtaWithPolylineResponseDTO etaWithPolyline;
    @JsonProperty("assigned_vehicle")
    private VehicleDTO assignedVehicle;
    @JsonProperty("collection_amount")
    private Double collectionAmount;
    @JsonProperty("final_agreed_fare")
    private Double finalAgreedFare;
    @JsonProperty("user_fare")
    private FinalFareResponseDTO.User userFare;
    @JsonProperty("new_fare")
    private Double newFare;
    @JsonProperty("locations")
    private List<TripTrackerLocationDTO> locations;
    @JsonProperty("user_info")
    private UserDetailsResponse userInfo;
    @JsonProperty("driver_info")
    private DriverInfo driverInfo;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @Embeddable
    public static class ETA {

        @JsonProperty("time_unit")
        private String timeUnit;

        @JsonProperty("distance_unit")
        private String distanceUnit;

        @JsonProperty("pick_up_eta")
        private Double pickUpEta;

        @JsonProperty("drop_off_eta")
        private Double dropOffEta;

        @JsonProperty("pick_up_distance")
        private Double pickUpDistance;

        @JsonProperty("drop_off_distance")
        private Double dropOffDistance;

        @JsonProperty("drop_off_distance_km")
        private Double dropOffDistanceKm;

    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @Embeddable
    public static class RouteNameDTO {

        @JsonProperty("geocode_name")
        private String geocodeName;

        @JsonProperty("location_type")
        private String locationType;

        @JsonProperty("stoppage_order")
        private Integer stoppageOrder;

    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @Embeddable
    public static class DriverInfo {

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
        private VehicleDTO assignedVehicle;
    }

}
