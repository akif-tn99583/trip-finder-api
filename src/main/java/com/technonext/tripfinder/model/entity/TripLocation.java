//package com.technonext.tripfinder.model.entity;
//
//import com.technonext.tripfinder.enam.Category;
//import com.technonext.tripfinder.enam.LocationType;
//import com.technonext.tripfinder.enam.Source;
//import jakarta.persistence.*;
//import lombok.*;
//
//@Entity
//@Table(name = "trip_location")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class TripLocation {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "trip_tracker_id", nullable = false)
//    private TripTracker tripTracker;
//
//    @Enumerated(EnumType.STRING)
//    @Column(name = "location_type", nullable = false)
//    private LocationType locationType;
//
//    @Column(name = "latitude")
//    private Double latitude;
//
//    @Column(name = "longitude")
//    private Double longitude;
//
//    @Column(name = "address")
//    private String address;
//
//    @Column(name = "geocode_name")
//    private String geocodeName;
//
//    @Enumerated(EnumType.STRING)
//    @Column(name = "category")
//    private Category category;
//
//    @Enumerated(EnumType.STRING)
//    @Column(name = "source")
//    private Source source;
//
//    @Column(name = "accuracy")
//    private String accuracy;
//
//    @Column(name = "place_id")
//    private String placeId;
//}
