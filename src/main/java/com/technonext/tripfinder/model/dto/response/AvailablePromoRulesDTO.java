package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public  class AvailablePromoRulesDTO {

    @JsonProperty("campaign_id")
    private String campaignId;

    @JsonProperty("campaign_name")
    private String campaignName;

    @JsonProperty("promo_code")
    private String promoCode;

    @JsonProperty("promo_type")
    private String promoType;

    @JsonProperty("discount_display")
    private String discountDisplay;

    @JsonProperty("expiry_date")
    private LocalDateTime expiryDate; //TODO: need to change to instant

    @JsonProperty("discount_rule_dto")
    private DiscountRuleDTO discountRuleDto;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class DiscountRuleDTO {

        private String name;

        @JsonProperty("discount_type")
        private String discountType;

        @JsonProperty("discount_value")
        private Double discountValue;

        @JsonProperty("max_discount_cap")
        private Double maxDiscountCap;

        @JsonProperty("min_fare_threshold")
        private Double minFareThreshold;

        @JsonProperty("requires_promo_code")
        private Boolean requiresPromoCode;

    }

}

