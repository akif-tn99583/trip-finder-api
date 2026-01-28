package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancellationAmountResponseDTO {
    @JsonProperty("cancellation_fee")
    private BigDecimal cancellationFee;
    @JsonProperty("currency")
    private String currency;
    @JsonProperty("message")
    private String message;
}
