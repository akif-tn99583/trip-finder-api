package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.Channel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent {


    @JsonProperty("eventId")
    private String eventId;


    @JsonProperty("traceId")
    private String traceId;


    @JsonProperty("userId")
    private String userId;


    @JsonProperty("channels")
    private Set<Channel> channels;


    @JsonProperty("templateCode")
    private String templateCode;


    @JsonProperty("locale")
    private String locale;


    @JsonProperty("data")
    private Map<String, Object> data;


    @JsonProperty("email")
    private EmailPayload email;


    @JsonProperty("sms")
    private SmsPayload sms;


    @JsonProperty("push")
    private PushPayload push;


    @JsonProperty("scheduleAt")
    private Instant scheduleAt;


    @JsonProperty("attrs")
    private Map<String, String> attrs;
}

