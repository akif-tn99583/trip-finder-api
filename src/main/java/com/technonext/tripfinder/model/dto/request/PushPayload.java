package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ReceiverType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PushPayload {


    @JsonProperty("event_id")
    private String eventId;


    @JsonProperty("receiver_id")
    private String receiverId;


    @JsonProperty("action_type")
    private String actionType;


    @JsonProperty("title")
    private String title;


    @JsonProperty("body")
    private String body;


    @JsonProperty("image_url")
    private String imageUrl;


    @JsonProperty("receiver")
    private ReceiverType receiver;


    @JsonProperty("payload")
    private Map<String, Object> payload;

}
