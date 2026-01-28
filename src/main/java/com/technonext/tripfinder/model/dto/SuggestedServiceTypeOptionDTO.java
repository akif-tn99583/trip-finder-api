package com.technonext.tripfinder.model.dto;

import com.technonext.tripfinder.enam.ServiceOption;
import com.technonext.tripfinder.enam.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SuggestedServiceTypeOptionDTO {

    private String code;
    private ServiceType serviceType;
    private ServiceOption serviceOption;
}
