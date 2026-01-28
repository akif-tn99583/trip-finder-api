package com.technonext.tripfinder.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@SuperBuilder
public class LatLng {

    @Schema(description = "Latitude", example = "23.789715")
    private Double latitude;

    @Schema(description = "Longitude", example = "90.414161")
    private Double longitude;

}
