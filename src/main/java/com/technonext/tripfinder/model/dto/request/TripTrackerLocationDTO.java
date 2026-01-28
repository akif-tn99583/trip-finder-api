package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.Category;
import com.technonext.tripfinder.enam.LocationType;
import com.technonext.tripfinder.enam.Source;
import com.technonext.tripfinder.model.entity.TripTracker;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripTrackerLocationDTO {

    @JsonProperty("location_type")
    private LocationType locationType; // e.g. SOURCE, PICKUP, DROP, DESTINATION, STOPPAGE

    @JsonProperty("latitude")
    private Double latitude;

    @JsonProperty("longitude")
    private Double longitude;

    @JsonProperty("address")
    private String address;

    @JsonProperty("geocode_name")
    private String geocodeName;

    @JsonProperty("category")
    private Category category;

    @JsonProperty("source")
    private Source source;

    @JsonProperty("accuracy")
    private String accuracy;

    @JsonProperty("place_id")
    private String placeId;

    @JsonProperty("stoppage_order")
    private Integer stoppageOrder;

    @JsonProperty("completed")
    private Boolean completed;

    @JsonProperty("completed_at")
    private Instant completedAt;

    @JsonProperty("completed_from_latitude")
    private Double completedFromLatitude;

    @JsonProperty("completed_from_longitude")
    private Double completedFromLongitude;
}
