package com.technonext.tripfinder.model.entity;

import com.technonext.tripfinder.enam.*;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "trip_search_request")
public class TripSearchRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trip_search_id", nullable = false, unique = true)
    private UUID tripSearchId;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "description")
    private String description;

    @Embedded
    private TripDetails tripDetails;

    @OneToMany(mappedBy = "tripSearchRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TripSearchLocation> locations = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Embeddable
    public static class TripDetails {

        @Enumerated(EnumType.STRING)
        @Column(name = "passenger_type")
        private PassengerType passengerType;

        @Column(name = "pickup_time")
        private Instant pickupTime;

        @Enumerated(EnumType.STRING)
        @Column(name = "trip_type")
        private TripType tripType;

        @Column(name = "suggested_service_id")
        private String suggestedServiceId;

        @Column(name = "suggested_service_name")
        private String suggestedServiceName;

        @Enumerated(EnumType.STRING)
        @Column(name = "service_category")
        private ServiceCategory serviceCategory;

        @Enumerated(EnumType.STRING)
        @Column(name = "schedule_type")
        private ScheduleType scheduleType;

        @Enumerated(EnumType.STRING)
        @Column(name = "booking_type")
        private BookingType bookingType;
    }
}
