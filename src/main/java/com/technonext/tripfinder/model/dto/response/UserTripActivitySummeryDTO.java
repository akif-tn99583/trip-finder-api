package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.IDriverTripActivitySummery;
import com.technonext.tripfinder.model.dto.IUserTripActivityProjection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserTripActivitySummeryDTO {

    @JsonProperty("total_trips")
    private Integer totalTrips;
    @JsonProperty("display_date")
    private String displayDate;
    @JsonProperty("date")
    private String date;
    @JsonProperty("trip_activity")
    private List<IUserTripActivityProjection> tripActivity;

}
