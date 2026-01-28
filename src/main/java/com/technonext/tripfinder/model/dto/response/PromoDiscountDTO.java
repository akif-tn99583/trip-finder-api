package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ServiceOption;
import com.technonext.tripfinder.enam.ServiceType;
import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class PromoDiscountDTO {

    @JsonProperty("service_type")
    private ServiceType serviceType;

    @JsonProperty("service_option")
    private ServiceOption serviceOption;

    @JsonProperty("discount_value")
    private Double discountValue;
}
