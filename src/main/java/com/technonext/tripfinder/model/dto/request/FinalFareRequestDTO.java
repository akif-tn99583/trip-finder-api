package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.PaymentMethod;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinalFareRequestDTO {

    @JsonProperty("service")
    private ServiceCriteriaDTO service;

    @JsonProperty("previous_cancelled_trip_services")
    private List<CancellationFeeServiceDetails> previousCancelledTripServices;

    @JsonProperty("time_unit")
    private String timeUnit;

    @JsonProperty("distance_unit")
    private String distanceUnit;

    @JsonProperty("trip_id")
    private String tripId;

    @JsonProperty("trip_search_id")
    private String tripSearchId;

    @JsonProperty("trip_request_id")
    private String tripRequestId;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("initial_pick_up_eta")
    private Integer initialPickUpEta;

    @JsonProperty("final_pick_up_eta")
    private Integer finalPickUpEta;

    @JsonProperty("initial_pick_up_distance")
    private Double initialPickUpDistance;

    @JsonProperty("final_pick_up_distance")
    private Double finalPickUpDistance;

    @JsonProperty("initial_drop_off_eta")
    private Integer initialDropOffEta;

    @JsonProperty("final_drop_off_eta")
    private Integer finalDropOffEta;

    @JsonProperty("initial_drop_off_distance")
    private Double initialDropOffDistance;

    @JsonProperty("final_drop_off_distance")
    private Double finalDropOffDistance;

    @JsonProperty("applied_promo_camp_id")
    private String appliedPromoCampId;

    @JsonProperty("applied_promo_code")
    private String appliedPromoCode;

    @JsonProperty("surge_multiplier")
    private Double surgeMultiplier;

    @JsonProperty("goto_pick_up_at")
    private Instant gotoPickUpAt;

    @JsonProperty("arrived_at")
    private Instant arrivedAt;

    @JsonProperty("started_at")
    private Instant startedAt;

    @JsonProperty("ended_at")
    private Instant endedAt;

    @JsonProperty("zone_info")
    private ZoneInfoDTO zoneInfo;

    @JsonProperty("driver_id")
    private String driverId;

    @JsonProperty("trip_accepted_time")
    private Instant tripAcceptedTime;

    @JsonProperty("final_agreed_fare")
    private Double finalAgreedFare;

    @JsonProperty("payment_method")
    private PaymentMethod paymentMethod;

}
