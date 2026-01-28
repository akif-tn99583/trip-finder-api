package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserTripActivityProjectionDTO {

    @JsonProperty("trip_id")
    private String tripId;

    @JsonProperty("status")
    private String status;

    // Fare & timing
    @JsonProperty("final_fare")
    private Double finalFare;

    @JsonProperty("paired_at")
    private Instant pairedAt;

    @JsonProperty("payment_method")
    private String paymentMethod;

    // Service details
    @JsonProperty("service_type")
    private String serviceType;

    @JsonProperty("service_option")
    private String serviceOption;

    @JsonProperty("service_category")
    private String serviceCategory;

    @JsonProperty("booking_type")
    private String bookingType;

    @JsonProperty("trip_type")
    private String tripType;

    @JsonProperty("schedule_type")
    private String scheduleType;

    // Location & address
    @JsonProperty("address")
    private String address;

    @JsonProperty("geocode_name")
    private String geocodeName;

    // Ratings
    @JsonProperty("rating_by_driver_to_user")
    private String ratingByDriverToUser;

    @JsonProperty("rating_by_user_to_driver")
    private String ratingByUserToDriver;

    @JsonProperty("rating_id")
    private String ratingId;

}
