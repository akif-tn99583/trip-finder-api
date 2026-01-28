package com.technonext.tripfinder.enam;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum PaymentMethod {
    @JsonProperty("bkash") BKASH,
    @JsonProperty("nagad") NAGAD,
    @JsonProperty("cash") CASH,
    @JsonProperty("card") CARD,
    @JsonProperty("wallet") WALLET,
    @JsonProperty("pay_later") PAY_LATER
}
