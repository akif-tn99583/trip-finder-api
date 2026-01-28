package com.technonext.tripfinder.validator;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.technonext.tripfinder.enam.ServiceOption;
import com.technonext.tripfinder.enam.ServiceType;
import com.technonext.tripfinder.service.internal.SuggestedServiceMappingService;
import com.technonext.tripfinder.utils.ServiceTypeOptionKey;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ServiceTypeOptionValidator {

    private final SuggestedServiceMappingService suggestedServiceMappingService;

    public Set<ServiceTypeOptionKey> validCombinations() throws JsonProcessingException {
        return Optional.ofNullable(suggestedServiceMappingService.getServiceTypeOption()).orElse(Collections.emptyList()).stream()
                .map(k -> new ServiceTypeOptionKey(k.getServiceType(), k.getServiceOption())).collect(Collectors.toSet());
    }

    public void validate(ServiceType serviceType, ServiceOption serviceOption) throws JsonProcessingException {
        ServiceTypeOptionKey key = new ServiceTypeOptionKey(serviceType, serviceOption);
        if (!validCombinations().contains(key)) {
            throw new IllegalArgumentException("Invalid serviceType and serviceOption combination");
        }
    }
}
