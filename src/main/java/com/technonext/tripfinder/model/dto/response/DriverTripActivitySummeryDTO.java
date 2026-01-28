package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.IDriverTripActivitySummery;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DriverTripActivitySummeryDTO {

    @JsonProperty("total_trips")
    private Integer totalTrips;
    @JsonProperty("total_earnings")
    private Double totalEarnings;
    @JsonProperty("formated_date")
    private String formatedDate;
    @JsonProperty("day_of_week")
    private String dayOfWeek;
    @JsonProperty("date")
    private String date;
    @JsonProperty("trip_activity")
    private List<DriverTripActivitySummaryResponseDTO> tripActivity;

}
