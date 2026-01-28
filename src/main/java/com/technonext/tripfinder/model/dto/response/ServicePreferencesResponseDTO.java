package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ServicePreferencesResponseDTO {

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("suggested_service_ids")
    private List<String> suggestedServiceIds;
}
