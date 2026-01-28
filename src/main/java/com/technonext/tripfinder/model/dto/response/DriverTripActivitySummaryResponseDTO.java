package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.RatingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverTripActivitySummaryResponseDTO {

    @JsonProperty("trip_id")
    private String tripId;

    @JsonProperty("status")
    private String status;

    // Date / Time display fields
    @JsonProperty("formatted_date")
    private String formattedDate;   // Jan 08

    @JsonProperty("day_of_week")
    private String dayOfWeek;        // Thursday

    @JsonProperty("ride_time")
    private String rideTime;         // 10:38 AM

    @JsonProperty("date")
    private String date;             // 08/01/26

    @JsonProperty("full_display")
    private String fullDisplay;      // Jan 08 Thursday

    // Fare & payment
    @JsonProperty("final_fare")
    private Double finalFare;

    @JsonProperty("paired_at")
    private Instant pairedAt;

    @JsonProperty("payment_method")
    private String paymentMethod;

    // Trip details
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
}
