package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionRequest {

    @JsonProperty("balance_type")
    @NotNull(message = "Balance type is required")
    private BalanceType balanceType;

    @JsonProperty("last_transaction_amount")
    @NotNull(message = "Transaction amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal lastTransactionAmount;

    @JsonProperty("flow_direction")
    @NotNull(message = "Flow direction is required")
    private FlowDirection flowDirection;

    @JsonProperty("payment_method")
    private PaymentMethod paymentMethod;

    @JsonProperty("reason")
    private String reason;

    @JsonProperty("transaction_type")
    private TransactionType transactionType;

    @JsonProperty("reference_type")
    @NotNull(message = "Reference type is required")
    @Size(max = 50, message = "Reference type cannot exceed 50 characters")
    private String referenceType;

    @JsonProperty("ride_type")
    @Size(max = 50, message = "Reference type cannot exceed 50 characters")
    private RideType rideType;

    @JsonProperty("reference_id")
    private String referenceId;

    @JsonProperty("service_source")
    @NotNull(message = "Service type is required")
    private ServiceSource serviceSource;

    @JsonProperty("trip_id")
    private String tripId;
}
