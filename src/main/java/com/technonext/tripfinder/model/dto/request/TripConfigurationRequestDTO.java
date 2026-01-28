package com.technonext.tripfinder.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.TripConfigurationType;
import com.technonext.tripfinder.validator.RequiredField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Map;

import static com.technonext.tripfinder.constants.Constant.TRIP_CONFIGURATION_NAME_REQUIRED;


@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class TripConfigurationRequestDTO {

    @RequiredField(message = TRIP_CONFIGURATION_NAME_REQUIRED)
    @JsonProperty("name")
    private String name;

    @JsonProperty("parent-id")
    private Long parentId;

    @JsonProperty("type")
    private TripConfigurationType type;

    @JsonProperty("code")
    private String code;

    @JsonProperty("policy")
    private Map<String, Object> policy;

}

