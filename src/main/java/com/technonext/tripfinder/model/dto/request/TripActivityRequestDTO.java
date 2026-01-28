package com.technonext.tripfinder.model.dto.request;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ServiceType;
import com.technonext.tripfinder.enam.TripStatus;
import com.technonext.tripfinder.enam.UserType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TripActivityRequestDTO {

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("statuses")
    private List<TripStatus> statuses;

    @JsonProperty("start_date")
    private Instant startDate;

    @JsonProperty("end_date")
    private Instant endDate;

    @JsonProperty("service_type")
    private ServiceType serviceType;

    @JsonProperty("page")
    @Builder.Default
    private Integer page = 0;

    @JsonProperty("size")
    @Builder.Default
    private Integer size = 10;

    @JsonProperty("sort_by")
    @Builder.Default
    private String sortBy = "pairedAt";

    @JsonProperty("sort_direction")
    @Builder.Default
    private String sortDirection = "DESC";

}
