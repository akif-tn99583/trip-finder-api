package com.technonext.tripfinder.config;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "external-services")
@Getter
@Setter
public class ExternalServiceProperties {

    private Map<String, ServiceConfig> services = new HashMap<>();

    @Data
    public static class ServiceConfig {
        private String baseUrl;
        private Map<String, String> endpoints = new HashMap<>();
        private String secretKey;
    }

    public String getFullUrl(String serviceName, String endpointName) {
        ServiceConfig config = services.get(serviceName);
        if (config == null) {
            throw new IllegalArgumentException("Service not found: " + serviceName);
        }
        String endpoint = config.getEndpoints().get(endpointName);
        if (endpoint == null) {
            throw new IllegalArgumentException("Endpoint not found: " + endpointName);
        }
        return config.getBaseUrl() + endpoint;
    }

    public String getSecretKey(String serviceName){
        ServiceConfig config = services.get(serviceName);
        return config.getSecretKey();
    };
}
