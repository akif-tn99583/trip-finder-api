package com.technonext.tripfinder.model.dto.request;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TripStatusRequestDTO {

    @JsonProperty("user_id")
    private String userId;   // user or driver id
    @JsonProperty("user_type")
    private String userType;  // user or driver

}
