package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinalFareResponseDTO {

    @JsonProperty("collection_amount")
    private Double collectionAmount;

    @JsonProperty("applied_promo_camp_id")
    private String appliedPromoCampId;

    @JsonProperty("applied_promo_code")
    private String appliedPromoCode;

    @JsonProperty("driver")
    private Driver driver;

    @JsonProperty("user")
    private User user;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Driver {
        @JsonProperty("collection")
        private DriverSection collection;

        @JsonProperty("earnings")
        private DriverSection earnings;

        @JsonProperty("final_calculation")
        private DriverSection finalCalculation;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class User {
        @JsonProperty("fare_breakdown")
        private UserSection fareBreakdown;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class DriverSection {
        @JsonProperty("title")
        private String title;

        @JsonProperty("final_pay")
        private Item finalPay;

        @JsonProperty("items")
        private List<Item> items;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class UserSection {
        @JsonProperty("title")
        private String title;

        @JsonProperty("final_pay")
        private Item finalPay;

        @JsonProperty("items")
        private List<Item> items;

        @JsonProperty("subtotal")
        private Item subtotal;

        @JsonProperty("adjustments")
        private List<Item> adjustments;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        @JsonProperty("key")
        private String key;

        @JsonProperty("label")
        private String label;

        @JsonProperty("amount")
        private BigDecimal amount;
    }

}
