package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.TripConfigurationType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;
import java.util.Map;


@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class TripConfigurationResponseDTO {

    private Long id;

    @JsonProperty("parent-id")
    private Long parentId;
    private String name;
    private TripConfigurationType type;
    private String code;
    private Map<String, Object> policy;
    private List<TripConfigurationResponseDTO> children;
}

