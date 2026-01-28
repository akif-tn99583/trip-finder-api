package com.technonext.tripfinder.model.entity;

import com.technonext.tripfinder.enam.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "trip_search_response_services")
public class TripSearchResponseServices {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_search_response_id", nullable = false)
    private TripSearchResponse tripSearchResponse;

    @OneToMany(mappedBy = "tripSearchResponseServices", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TripSearchResponsePromo> services;

    @Column(name = "seat_capacity")
    private String seatCapacity;

    @Column(name = "display_name")
    private String displayName;

    @Column(name = "description")
    private String description;

    @Column(name = "tags")
    private String tags;

    @Embedded
    private ServiceDetailsSearch service;

    @Embedded
    private ETA eta;

    @Embedded
    private Fare fare;

    @Embedded
    private Bidding bidding;

    @Column(name = "promo_campaign_Ids")
    private String promoCampaignIds;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @Embeddable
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

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @Embeddable
    public static class Fare {
        @Column(name = "actual_suggested_fare")
        private Integer actualSuggestedFare;

        @Column(name = "suggested_fare")
        private Integer suggestedFare;

        @Column(name = "max_fare")
        private Integer maxFare;

        @Column(name = "min_fare")
        private Integer minFare;

        @Column(name = "increase_steps")
        private Integer increaseSteps;

        @Column(name = "decrease_steps")
        private Integer decreaseSteps;

        @Column(name = "currency")
        private String currency;

        @Column(name = "company_get")
        private BigDecimal companyGet;

        @Column(name = "driver_get")
        private BigDecimal driverGet;

        @Column(name = "applied_promo_camp_id")
        private String appliedPromoCampId;

        @Column(name = "applied_promo_code")
        private String appliedPromoCode;

        @Column(name = "applied_promo_amount")
        private BigDecimal appliedPromoAmount;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @Embeddable
    public static class Bidding {
        @Column(name = "bidding_allowed")
        private Boolean biddingAllowed;

        @Column(name = "bid_step_amount")
        private String bidStepAmount;
    }

}



