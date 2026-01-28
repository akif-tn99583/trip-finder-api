package com.technonext.tripfinder.model.dto;

import com.technonext.tripfinder.enam.BalanceType;
import com.technonext.tripfinder.enam.FlowDirection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
public class BalanceFlow {
    private final BalanceType balanceType;
    private final FlowDirection flowDirection;
    private final BigDecimal amount;

    public BalanceFlow(BalanceType balanceType, FlowDirection flowDirection, BigDecimal amount) {
        this.balanceType = balanceType;
        this.flowDirection = flowDirection;
        this.amount = amount;
    }

    public BalanceType getBalanceType() { return balanceType; }
    public FlowDirection getFlowDirection() { return flowDirection; }
    public BigDecimal getAmount() { return amount; }
}
