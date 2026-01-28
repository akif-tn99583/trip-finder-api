package com.technonext.tripfinder.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.dto.response.AvailablePromoRulesDTO;
import com.technonext.tripfinder.model.dto.response.FinalFareResponseDTO;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
@Table(name = "trip_request")
public class TripRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_trip_request_id", nullable = false, unique = true)
    private String clientTripRequestId;

    @Column(name = "trip_search_id", nullable = false)
    private String tripSearchId;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "user_name")
    private String userName;

    @Column(name = "paired_driver_id")
    private String pairedDriverId;

    @Column(name = "paired_driver_name")
    private String pairedDriverName;

    @Column(name = "suggested_service_id")
    private String suggestedServiceId;

    @Column(name = "suggested_service_name")
    private String suggestedServiceName;

    @Column(name = "auto_accept")
    private Boolean autoAccept;

    @OneToMany(mappedBy = "tripRequest", cascade = CascadeType.ALL, orphanRemoval = true , fetch = FetchType.EAGER)
    @Builder.Default
    private List<TripRequestLocation> locations = new ArrayList<>();

    @OneToMany(mappedBy = "tripRequest", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<DriverLocation> driversLocation = new ArrayList<>();

    @Column(name ="preferences")
    private String preferences; //TODO: change to list if multiple preferences are needed

    @Enumerated(EnumType.STRING)
    @Column(name ="status")
    private TripRequestStatus status;

    @Embedded
    private TripDetails tripDetails;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @Embeddable
    public static class TripDetails {

        @Embedded
        private ServiceCriteria service;

        @Column(name = "seat_capacity")
        private String seatCapacity;

        @Column(name = "display_name")
        private String displayName;

        @Column(name = "description")
        private String description;

        @Column(name = "tag")
        private String tag;  //TODO: change to list if multiple tags are needed

        @Embedded
        private ETA eta;

        @Embedded
        private Fare fare;

        @Embedded
        private Bidding bidding;

        @Embedded
        private Promo promo;

    }

    @Column(name = "requested_at")
    private Instant requestedAt;


    @Embeddable
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ServiceCriteria {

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

        @Column(name = "drop_off_eta")
        private Integer dropOffEta;

        @Column(name = "pick_up_distance")
        private Double pickUpDistance;

        @Column(name = "drop_off_distance")
        private Double dropOffDistance;

        @Column(name = "drop_off_distance_km")
        private Double dropOffDistanceKm;

        @Column(name = "route_segments")
        private String routeSegments;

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
    @Column(name = "payment_method")
    private PaymentMethod paymentMethod;
}
