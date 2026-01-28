package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.PaymentMethod;
import com.technonext.tripfinder.model.dto.LocationDTO;
import com.technonext.tripfinder.model.dto.response.AvailablePromoRulesDTO;
import com.technonext.tripfinder.model.dto.response.RouteSegmentDTO;
import com.technonext.tripfinder.validator.RequiredField;
import lombok.*;

import java.util.List;

import static com.technonext.tripfinder.constants.Constant.*;


@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
public class TripRequestDTO {

    @JsonProperty("user_id")
    private String userId;

    @JsonIgnore
    @JsonProperty("participants_id")
    private String participantsId;

    @JsonProperty("client_trip_request_id")
    private String clientTripRequestId;

    @JsonProperty("trip_search_id")
    private String tripSearchId;

    @JsonProperty("suggested_service_id")
    private String suggestedServiceId;

    @JsonProperty("suggested_service_name")
    private String suggestedServiceName;

    @JsonProperty("auto_accept")
    @Builder.Default
    private Boolean autoAccept = false;

    @RequiredField(message = SOURCE_LOCATION_REQUIRED)
    @JsonProperty("source_location")
    private LocationDTO sourceLocation;

    @RequiredField(message = PICKUP_REQUIRED)
    @JsonProperty("pickup")
    private LocationDTO pickup;

    @RequiredField(message = DROP_REQUIRED)
    @JsonProperty("drop")
    private LocationDTO drop;

    @RequiredField(message = DESTINATION_REQUIRED)
    @JsonProperty("destination")
    private LocationDTO destination;

    @JsonProperty("stoppages")
    private List<LocationDTO> stoppages;

    @JsonProperty("preferences")
    private List<UserPreferenceDTO> preferences;

    @JsonProperty("trip_details")
    private TripDetails tripDetails;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class TripDetails {

        @JsonProperty("service")
        private ServiceCriteriaDTO service;

        @JsonProperty("seat_capacity")
        private String seatCapacity;

        @JsonProperty("display_name")
        private String displayName;

        @JsonProperty("description")
        private String description;

        @JsonProperty("tag")
        private List<String> tag;

        @JsonProperty("eta")
        private ETA eta;

        @JsonProperty("fare")
        private FareDTO fare;

        @JsonProperty("bidding")
        private Bidding bidding;

        @JsonProperty("promo")
        private Promo promo;

    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ETA {

        @JsonProperty("time_unit")
        private String timeUnit;

        @JsonProperty("distance_unit")
        private String distanceUnit;

        @JsonProperty("pick_up_eta")
        private Integer pickUpEta;

        @JsonProperty("drop_off_eta")
        private Integer dropOffEta;

        @JsonProperty("pick_up_distance")
        private Double pickUpDistance;

        @JsonProperty("drop_off_distance")
        private Double dropOffDistance;

        @JsonProperty("drop_off_distance_km")
        private Double dropOffDistanceKm;

        @JsonProperty("route_segments")
        private List<RouteSegmentDTO> routeSegments;

    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Bidding {

        @JsonProperty("bidding_allowed")
        private Boolean biddingAllowed;

    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Promo {

        @JsonProperty("is_changed")
        private Boolean isChanged;

        @JsonProperty("suggested_promo_camp_id")
        private String suggestedPromoCampId;

        @JsonProperty("suggested_promo_code")
        private String suggestedPromoCode;

        @JsonProperty("applied_promo_camp_id")
        private String appliedPromoCampId;

        @JsonProperty("applied_promo_code")
        private String appliedPromoCode;

        @JsonProperty("available_promo_rule")
        private AvailablePromoRulesDTO availablePromoRule;

    }

    @JsonProperty("payment_method")
    private PaymentMethod paymentMethod;
}

