package com.technonext.tripfinder.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.Category;
import com.technonext.tripfinder.enam.Source;
import jakarta.persistence.Embeddable;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Embeddable
@SuperBuilder
public class LocationDTO extends LatLng{

    private String address;
    @JsonProperty("geocode_name")
    private String geocodeName;
    private Category category;
    private Source source;
    private String accuracy;
    @JsonProperty("place_id")
    private String placeId;
    @JsonProperty("stoppage_order")
    private Integer stoppageOrder;
}