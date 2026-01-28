package com.technonext.tripfinder.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.model.dto.request.TripTrackerLocationDTO;
import com.technonext.tripfinder.model.dto.response.FinalFareResponseDTO;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserTripActivityDTO {

    @JsonProperty("trip_id")
    private String tripId;

    @JsonProperty("trip_search_id")
    private String tripSearchId;

    @JsonProperty("trip_request_id")
    private String tripRequestId;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("paired_driver_id")
    private String pairedDriverId;

    @JsonProperty("status")
    private TripStatus status;

    @JsonProperty("service_type")
    private ServiceType serviceType;

    @JsonProperty("service_option")
    private ServiceOption serviceOption;

    @JsonProperty("booking_type")
    private BookingType bookingType;

    @JsonProperty("service_category")
    private ServiceCategory serviceCategory;

    @JsonProperty("trip_type")
    private TripType tripType;

    @JsonProperty("schedule_type")
    private ScheduleType scheduleType;

    @JsonProperty("paired_at")
    private Instant pairedAt;

    @JsonProperty("goto_pick_up_at")
    private Instant gotoPickUpAt;

    @JsonProperty("arrived_at")
    private Instant arrivedAt;

    @JsonProperty("started_at")
    private Instant startedAt;

    @JsonProperty("ended_at")
    private Instant endedAt;

    @JsonProperty("cancelled_at")
    private Instant cancelledAt;

    @JsonProperty("cancelled_by")
    private CancelledBy cancelledBy;

    @JsonProperty("cancel_reason")
    private String cancelReason;

    @JsonProperty("final_fare_breakdown")
    private FinalFareResponseDTO finalFareBreakdown;

    @JsonProperty("locations")
    private List<TripTrackerLocationDTO> locations;

    @JsonProperty("rating_by_driver_status")
    private RatingStatus ratingByDriverToUser;

    @JsonProperty("rating_by_user_status")
    private RatingStatus ratingByUserToDriver;

    @JsonProperty("rating_value_by_user")
    private Integer ratingValueByUser;

    @JsonProperty("rating_value_by_driver")
    private Integer ratingValueByDriver;

    @JsonProperty("rating_id")
    private String ratingId;

    @Column(name = "vehicle_name")
    private String vehicleName;

    @Column(name = "vehicle_model")
    private String vehicleModel;

    @Column(name = "vehicle_brand")
    private String vehicleBrand;

    @Column(name = "vehicle_year")
    private Integer vehicleYear;

    @Column(name = "vehicle_color")
    private String vehicleColor;

    @Column(name = "number_plate")
    private String numberPlate;

    @JsonProperty("driver_info")
    private  DriverInfoDTO driverInfo;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class DriverInfoDTO {

        @JsonProperty("driver_id")
        private String driverId;

        @JsonProperty("name")
        private String name;

        @JsonProperty("mobile_number")
        private String mobileNumber;

        @JsonProperty("email")
        private String email;

        @JsonProperty("profile_picture_path")
        private String profilePicturePath;

        @JsonProperty("account_status")
        private AccountStatus accountStatus;

        @JsonProperty("rating")
        private Double rating;

        @JsonProperty("total_ride")
        private String totalRide;

    }

    @Column(name = "time_unit")
    private String timeUnit;

    @Column(name = "distance_unit")
    private String distanceUnit;

    @Column(name = "final_pick_up_eta")
    private Integer finalPickUpEta;

    @Column(name = "final_drop_off_eta")
    private Integer finalDropOffEta;

    @Column(name = "final_pick_up_distance")
    private Double finalPickUpDistance;

    @Column(name = "final_drop_off_distance")
    private Double finalDropOffDistance;


}
