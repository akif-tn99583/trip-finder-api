package com.technonext.tripfinder.model.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.technonext.tripfinder.enam.Category;
import com.technonext.tripfinder.enam.LocationType;
import com.technonext.tripfinder.enam.Source;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "trip_tracker_location")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripTrackerLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_tracker_id", nullable = false)
    @JsonBackReference
    private TripTracker tripTracker;

    @Enumerated(EnumType.STRING)
    @Column(name = "location_type", nullable = false)
    private LocationType locationType; // e.g. SOURCE, PICKUP, DROP, DESTINATION, STOPPAGE

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "address")
    private String address;

    @Column(name = "geocode_name")
    private String geocodeName;

    @Enumerated(EnumType.STRING)
    @Column(name = "category")
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(name = "source")
    private Source source;

    @Column(name = "accuracy")
    private String accuracy;

    @Column(name = "place_id")
    private String placeId;

    @Column(name = "stoppage_order")
    private Integer stoppageOrder;

    @Column(name = "completed", nullable = false)
    private Boolean completed;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "active", nullable = false)
    private Boolean active;

    @Column(name = "completed_from_latitude")
    private Double completedFromLatitude;

    @Column(name = "completed_from_longitude")
    private Double completedFromLongitude;
}
