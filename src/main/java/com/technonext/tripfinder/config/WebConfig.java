package com.technonext.tripfinder.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final StringToEnumConverterFactory enumConverterFactory;

    public WebConfig(StringToEnumConverterFactory enumConverterFactory) {
        this.enumConverterFactory = enumConverterFactory;
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverterFactory(enumConverterFactory);
    }
}


