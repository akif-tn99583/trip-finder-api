package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MetaData {

    @JsonProperty("timestamp")
    private String timestamp;

    @JsonProperty("trace_id")
    private String traceId;

    @JsonProperty("api_version")
    private String apiVersion;

    @JsonProperty("request_id")
    private String requestId;

    @JsonProperty("environment")
    private String environment;

    @JsonProperty("region")
    private String region;

    @JsonProperty("client_ip")
    private String clientIp;

    @JsonProperty("request_time")
    private Long requestTime;

    @JsonProperty("correlation_id")
    private String correlationId;

    @JsonProperty("rate_limit")
    private RateLimit rateLimit;
}

