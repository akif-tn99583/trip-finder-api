package com.technonext.tripfinder.mapper;

import com.technonext.tripfinder.enam.TripConfigurationType;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class TripConfigurationTypeConverter implements Converter<String, TripConfigurationType> {

    @Override
    public TripConfigurationType convert(String value) {
        return TripConfigurationType.fromValue(value);
    }

}
