package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DriverPreferredDestinationDTO {

    @JsonProperty("driver_id")
    private String driverId;

    @JsonProperty("latitude")
    private double latitude;

    @JsonProperty("longitude")
    private double longitude;

    @JsonProperty("city")
    private String city;

    @JsonProperty("state")
    private String state;

    @JsonProperty("country")
    private String country;

    @JsonProperty("priority")
    private int priority;

    @JsonProperty("group_name")
    private String groupName;

    @JsonProperty("display_name")
    private String displayName;

    @JsonProperty("geocode_name")
    private String geocodeName;

    @JsonProperty("formatted_address")
    private String formattedAddress;

    @JsonProperty("street_name")
    private String streetName;

    @JsonProperty("postal_code")
    private String postalCode;
}
