package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.model.dto.LocationDTO;
import com.technonext.tripfinder.model.dto.response.AvailablePromoRulesDTO;
import com.technonext.tripfinder.model.dto.response.DriverStatusEndResponseDTO;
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
public class TripTrackerDTO {

    @JsonProperty("trip_id")
    private String tripId;

    @JsonProperty("trip_search_id")
    private String tripSearchId;

    @JsonProperty("trip_request_id")
    private String tripRequestId;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("user_name")
    private String userName;

    @JsonProperty("paired_driver_id")
    private String pairedDriverId;

    @JsonProperty("paired_driver_name")
    private String pairedDriverName;

    @JsonProperty("status")
    private TripStatus status;

    @JsonProperty("service")
    private ServiceDetailsSearch service;

    @JsonProperty("eta")
    private ETA eta;

    @JsonProperty("fare")
    private Fare fare;

    @JsonProperty("bidding")
    private Bidding bidding;

    @JsonProperty("promo")
    private Promo promo;

    @JsonProperty("preferences")
    private String preferences;

    @JsonProperty("tags")
    private String tags;

    @JsonProperty("paired_at")
    private Instant pairedAt;

    @JsonProperty("goto_pick_up_at")
    private Instant gotoPickUpAt;

    @JsonProperty("arrived_at")
    private Instant arrivedAt;

    @JsonProperty("started_at")
    private Instant startedAt;

    @JsonProperty("end_at")
    private Instant endAt;

    @JsonProperty("cancelled_at")
    private Instant cancelledAt;

    @JsonProperty("cancelled_by")
    private CancelledBy cancelledBy;

    @JsonProperty("cancel_reason")
    private String cancelReason;

    @JsonProperty("current_lat")
    private Double currentLat;

    @JsonProperty("current_lng")
    private Double currentLng;

    @JsonProperty("source_location")
    private LocationDTO sourceLocation;

    @JsonProperty("pickup")
    private LocationDTO pickup;

    @JsonProperty("drop")
    private LocationDTO drop;

    @JsonProperty("destination")
    private LocationDTO destination;

    @JsonProperty("stoppages")
    private List<LocationDTO> stoppages;

    @JsonProperty("socket_metadata")
    private TripEventsKafkaMessageDTO socketMetadata;

    @JsonProperty("final_fare_breakdown")
    private FinalFareResponseDTO finalFareBreakdown;

    @JsonProperty("vehicle_name")
    private String vehicleName;

    @JsonProperty("vehicle_model")
    private String vehicleModel;

    @JsonProperty("vehicle_brand")
    private String vehicleBrand;

    @JsonProperty("vehicle_year")
    private Integer vehicleYear;

    @JsonProperty("vehicle_color")
    private String vehicleColor;

    @JsonProperty("number_plate")
    private String numberPlate;

    @JsonProperty("is_changed_location")
    private Boolean isChangedLocation;



    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ServiceDetailsSearch {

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
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ETA {

        @Column(name = "time_unit")
        private String timeUnit;

        @Column(name = "distance_unit")
        private String distanceUnit;

        @JsonProperty("pick_up_eta")
        private Integer pickUpEta;

        @JsonProperty("final_pick_up_eta")
        private Integer finalPickUpEta;

        @JsonProperty("drop_off_eta")
        private Integer dropOffEta;

        @JsonProperty("final_drop_off_eta")
        private Integer finalDropOffEta;

        @JsonProperty("pick_up_distance")
        private Double pickUpDistance;

        @JsonProperty("final_pick_up_distance")
        private Double finalPickUpDistance;

        @JsonProperty("drop_off_distance")
        private Double dropOffDistance;

        @JsonProperty("final_drop_off_distance")
        private Double finalDropOffDistance;

        @JsonProperty("drop_off_distance_km")
        private Double dropOffDistanceKm;

        @JsonProperty("final_drop_off_distance_km")
        private Double finalDropOffDistanceKm;

        @JsonProperty("route_segments")
        private String routeSegments;

        @JsonProperty("final_route_segments")
        private String finalRouteSegments;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Fare {

        @JsonProperty("actual_suggested_fare")
        private Double actualSuggestedFare;

        @JsonProperty("suggested_fare")
        private Double suggestedFare;

        @JsonProperty("offered_fare")
        private Double offeredFare;

        @JsonProperty("final_agreed_fare")
        private Double finalAgreedFare;

        @JsonProperty("final_fare")
        private Double finalFare;

        @JsonProperty("max_fare")
        private Double maxFare;

        @JsonProperty("min_fare")
        private Double minFare;

        @JsonProperty("increase_steps")
        private String increaseSteps;

        @JsonProperty("decrease_steps")
        private String decreaseSteps;

        @JsonProperty("currency")
        private String currency;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Bidding {

        @JsonProperty("bidding_allowed")
        private Boolean biddingAllowed;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Promo {

        @JsonProperty("is_changed_promo")
        private Boolean isChangedPromo;

        @JsonProperty("suggested_promo_camp_id")
        private String suggestedPromoCampId;

        @JsonProperty("suggested_promo_code")
        private String suggestedPromoCode;

        @JsonProperty("applied_promo_camp_id")
        private String appliedPromoCampId;

        @JsonProperty("applied_promo_code")
        private String appliedPromoCode;

        @JsonProperty("available_promo_rule")
        private AvailablePromoRulesDTO availablePromoRule;

    }


    @JsonProperty("rating_by_driver_status")
    private RatingStatus ratingByDriverToUser;

    @JsonProperty("rating_by_user_status")
    private RatingStatus ratingByUserToDriver;

    @JsonProperty("rating_value_by_user")
    private Integer ratingValueByUser;

    @JsonProperty("rating_value_by_driver")
    private Integer ratingValueByDriver;

    @JsonProperty("payment_method")
    private PaymentMethod paymentMethod;

    @JsonIgnore
    @JsonProperty("trip_end_response")
    private DriverStatusEndResponseDTO tripEndResponse;

    @JsonIgnore
    @JsonProperty("transaction_status")
    private String transactionStatus;
}
