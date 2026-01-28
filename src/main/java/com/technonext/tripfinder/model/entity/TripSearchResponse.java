package com.technonext.tripfinder.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "trip_search_response")
public class TripSearchResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "trip_search_id", nullable = false, unique = true)
    private UUID tripSearchId;

    @Column(name = "calculate_on_type_only")
    private Boolean calculateOnTypeOnly;

    @Column(name = "time_unit")
    private String timeUnit;

    @Column(name = "distance_unit")
    private String distanceUnit;

    @Column(name = "source_to_pickup_eta_duration")
    private String sourceToPickupEtaDuration;

    @Column(name = "status")
    private String status;

    @Column(name = "service_count")
    private Integer serviceCount;

    @OneToMany(mappedBy = "tripSearchResponse", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TripSearchResponseServices> services;

}
