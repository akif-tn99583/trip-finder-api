package com.technonext.tripfinder.utils;

import com.technonext.tripfinder.enam.ServiceOption;
import com.technonext.tripfinder.enam.ServiceType;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@AllArgsConstructor
@EqualsAndHashCode
public class ServiceTypeOptionKey {
    private ServiceType serviceType;
    private ServiceOption serviceOption;
}
