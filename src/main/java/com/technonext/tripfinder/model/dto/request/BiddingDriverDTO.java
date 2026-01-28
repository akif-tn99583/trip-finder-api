package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BiddingDriverDTO {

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

    @JsonProperty("driver_distance_to_pick_up")
    private Double driverDistanceToPickUp;

    @JsonProperty("driver_time_to_pick_up")
    private Integer driverTimeToPickUp;

    @JsonProperty("pick_up_to_drop_off_distance")
    private Double pickUpToDropOffDistance;

    @JsonProperty("pick_up_to_drop_off_time")
    private Integer pickUpToDropOffTime;

    @JsonProperty("total_ride")
    private String totalRide;

    @JsonProperty("assigned_vehicle")
    private VehicleDTO assignedVehicle;

}
