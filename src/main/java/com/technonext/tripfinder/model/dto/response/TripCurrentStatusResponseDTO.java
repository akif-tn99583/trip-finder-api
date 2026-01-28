package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.TripRequestStatus;
import com.technonext.tripfinder.enam.TripState;
import com.technonext.tripfinder.enam.TripStatus;
import com.technonext.tripfinder.model.dto.request.TripEventsKafkaMessageDTO;
import com.technonext.tripfinder.model.dto.request.TripRequestDTO;
import com.technonext.tripfinder.model.entity.TripRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TripCurrentStatusResponseDTO {

    @JsonProperty("trip_state")
    private TripState tripState;

    @JsonProperty("trip_request_status")
    private TripRequestStatus tripRequestStatus;

    @JsonProperty("trip_status")
    private TripStatus tripStatus;

    @JsonProperty("trip_request")
    private TripRequestDTO tripRequest;

    @JsonProperty("trip_response")
    private TripResponseDTO tripResponse;

    @JsonProperty("user_active_bids")
    private UserBiddingSessionDetailsResponse userActiveBid;

    @JsonProperty("driver_active_bids")
    private List<ActiveBidsResponse> driverActiveBids;

    @JsonProperty("socket_meta_data")
    private TripEventsKafkaMessageDTO socketMetaData;

    @JsonProperty("trip_end_response")
    private DriverStatusEndResponseDTO tripEndResponse;

}
