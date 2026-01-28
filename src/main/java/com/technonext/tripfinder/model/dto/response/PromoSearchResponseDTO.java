package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.model.dto.request.ServiceCriteriaDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PromoSearchResponseDTO {

    @JsonProperty("promo_search_id")
    private String promoSearchId;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("has_available_promos")
    private boolean hasAvailablePromos;

    @JsonProperty("service_wise_rules")
    private List<ServiceWiseRule> serviceWiseRules;

    private String message;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ServiceWiseRule {

        private ServiceCriteriaDTO service;

        @JsonProperty("available_promo_rules")
        private List<AvailablePromoRulesDTO> availablePromoRules;

    }

}
