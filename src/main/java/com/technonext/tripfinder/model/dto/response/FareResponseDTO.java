package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FareResponseDTO {

    @JsonProperty("service_type")
    private ServiceType serviceType;

    private String currency;

    private List<Participants> participants;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Participants {

        @JsonProperty("participant_id")
        private String participantId;

        private BigDecimal fare;

        @JsonProperty("sub_total_fare")
        private BigDecimal subTotalFare;
    }
}
