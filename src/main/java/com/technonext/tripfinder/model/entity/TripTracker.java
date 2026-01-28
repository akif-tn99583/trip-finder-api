package com.technonext.tripfinder.model.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.model.dto.request.TripEventsKafkaMessageDTO;
import com.technonext.tripfinder.model.dto.response.AvailablePromoRulesDTO;
import com.technonext.tripfinder.model.dto.response.DriverStatusEndResponseDTO;
import com.technonext.tripfinder.model.dto.response.FinalFareResponseDTO;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "trip_tracker")
public class TripTracker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trip_id", nullable = false, unique = true)
    private String tripId;

    @Column(name = "trip_search_id")
    private String tripSearchId;

    @Column(name = "trip_request_id")
    private String tripRequestId;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "user_name")
    private String userName;

    @Column(name = "paired_driver_id")
    private String pairedDriverId;

    @Column(name = "paired_driver_name")
    private String pairedDriverName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TripStatus status;

    @Column(name = "stoppage_order")
    private Integer stoppageOrder;

    @Embedded
    private ServiceDetailsSearch service;

    @Embedded
    private ETA eta;

    @Embedded
    private Fare fare;

    @Embedded
    private Bidding bidding;

    @Embedded
    private Promo promo;

    @Column(name ="preferences")
    private String preferences;

    @Column(name ="tags")
    private String tags;

    @Column(name = "paired_at")
    private Instant pairedAt;

    @Column(name = "goto_pick_up_at")
    private Instant gotoPickUpAt;

    @Column(name = "arrived_at")
    private Instant arrivedAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "ended_at")
    private Instant endedAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "cancelled_by")
    private CancelledBy cancelledBy;

    @Column(name = "cancel_reason")
    private String cancelReason;

    @Column(name = "driver_current_lat")
    private Double driverCurrentLat;

    @Column(name = "driver_current_lng")
    private Double driverCurrentLng;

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

    @OneToMany(mappedBy = "tripTracker", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonManagedReference
    @Builder.Default
    private List<TripTrackerLocation> locations = new ArrayList<>();

    @Type(JsonType.class)
    @Column(name = "socket_metadata", columnDefinition = "jsonb")
    private TripEventsKafkaMessageDTO socketMetadata;

    @Type(JsonType.class)
    @Column(name = "final_fare_breakdown", columnDefinition = "jsonb")
    private FinalFareResponseDTO finalFareBreakdown;

    @Column(name = "is_changed_location")
    private Boolean isChangedLocation;

    @Embeddable
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ServiceDetailsSearch {

        @Enumerated(EnumType.STRING)
        @Column(name = "service_type")
        private ServiceType serviceType;

        @Enumerated(EnumType.STRING)
        @Column(name = "service_option")
        private ServiceOption serviceOption;

        @Enumerated(EnumType.STRING)
        @Column(name = "booking_type")
        private BookingType bookingType;

        @Enumerated(EnumType.STRING)
        @Column(name = "service_category")
        private ServiceCategory serviceCategory;

        @Enumerated(EnumType.STRING)
        @Column(name = "trip_type")
        private TripType tripType;

        @Enumerated(EnumType.STRING)
        @Column(name = "schedule_type")
        private ScheduleType scheduleType;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @Embeddable
    public static class ETA {

        @Column(name = "time_unit")
        private String timeUnit;

        @Column(name = "distance_unit")
        private String distanceUnit;

        @Column(name = "pick_up_eta")
        private Integer pickUpEta;

        @Column(name = "final_pick_up_eta")
        private Integer finalPickUpEta;

        @Column(name = "drop_off_eta")
        private Integer dropOffEta;

        @Column(name = "final_drop_off_eta")
        private Integer finalDropOffEta;

        @Column(name = "pick_up_distance")
        private Double pickUpDistance;

        @Column(name = "final_pick_up_distance")
        private Double finalPickUpDistance;

        @Column(name = "drop_off_distance")
        private Double dropOffDistance;

        @Column(name = "final_drop_off_distance")
        private Double finalDropOffDistance;

        @Column(name = "drop_off_distance_km")
        private Double dropOffDistanceKm;

        @Column(name = "final_drop_off_distance_km")
        private Double finalDropOffDistanceKm;

        @Column(name = "route_segments")
        private String routeSegments;

        @Column(name = "final_route_segments")
        private String finalRouteSegments;

    }

    @Embeddable
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Fare {

        @Column(name = "actual_suggested_fare")
        private double actualSuggestedFare;

        @Column(name = "suggested_fare")
        private double suggestedFare;

        @Column(name = "offered_fare")
        private double offeredFare;

        @Column(name ="final_agreed_fare")
        private Double finalAgreedFare;

        @Column(name = "final_fare")
        private Double finalFare;

        @Column(name = "max_fare")
        private double maxFare;

        @Column(name = "min_fare")
        private double minFare;

        @Column(name = "increase_steps")
        private String increaseSteps;

        @Column(name = "decrease_steps")
        private String decreaseSteps;

        @Column(name = "currency")
        private String currency;
    }

    @Embeddable
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Bidding {

        @Column(name = "bidding_allowed")
        private Boolean biddingAllowed;
    }

    @Embeddable
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Promo {

        @Column(name = "is_changed_promo")
        private Boolean isChangedPromo;

        @Column(name = "suggested_promo_camp_id")
        private String suggestedPromoCampId;

        @Column(name = "suggested_promo_code")
        private String suggestedPromoCode;

        @Column(name = "applied_promo_camp_id")
        private String appliedPromoCampId;

        @Column(name = "applied_promo_code")
        private String appliedPromoCode;

        @Type(JsonType.class)
        @Column(name = "available_promo_rule")
        private AvailablePromoRulesDTO availablePromoRule;

    }

    @Enumerated(EnumType.STRING)
    @Column(name = "rating_by_driver_status")
    private RatingStatus ratingByDriverToUser;

    @Enumerated(EnumType.STRING)
    @Column(name = "rating_by_user_status")
    private RatingStatus ratingByUserToDriver;

    @Column(name = "rating_value_by_user")
    private Integer ratingValueByUser;

    @Column(name = "rating_value_by_driver")
    private Integer ratingValueByDriver;

    @Column(name = "rating_id")
    private String ratingId;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method")
    private PaymentMethod paymentMethod;

    @Type(JsonType.class)
    @Column(name = "trip_end_response", columnDefinition = "jsonb")
    private DriverStatusEndResponseDTO tripEndResponse;

    @Column(name = "transaction_status", length = 30)
    private String transactionStatus;


}

