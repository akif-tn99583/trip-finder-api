package com.technonext.tripfinder.logging.impl;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.technonext.tripfinder.logging.LoggerStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Slf4j
@Service
public class LoggingService implements LoggerStrategy {

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            //.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .enable(SerializationFeature.INDENT_OUTPUT)
            .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
            .setSerializationInclusion(JsonInclude.Include.NON_NULL)
            .setSerializationInclusion(JsonInclude.Include.NON_EMPTY);

    @Override
    public void logRequestPayload(String className, String methodName, Object[] args) {
        try {
            if (args == null || args.length == 0) {
                log.info("📥 REQUEST PAYLOAD: {}.{}() with json: []", className, methodName);
                return;
            }

            String[] jsonArgs = Arrays.stream(args)
                    .map(arg -> {
                        try {
                            return mapper.writeValueAsString(arg);
                        } catch (Exception e) {
                            return "\"<unserializable>\"";
                        }
                    })
                    .toArray(String[]::new);

            log.info("📥 REQUEST PAYLOAD: {}.{}() with json: {}", className, methodName, Arrays.toString(jsonArgs));
        } catch (Exception e) {
            log.info("📥 REQUEST PAYLOAD: {}.{}() with args: {}", className, methodName, args);
        }
    }

    @Override
    public void logResponsePayload(String className, String methodName, Object result) {
        try {
            String resultJson = result == null ? "null" : mapper.writeValueAsString(result);
            log.info("📤 RESPONSE PAYLOAD: {}.{}() returned:\n{}", className, methodName, resultJson);
        } catch (Exception e) {
            log.info("📤 RESPONSE PAYLOAD: {}.{}() returned: {}", className, methodName, result);
        }
    }

    public void logError(String className, String methodName, Throwable ex, Object[] args) {
        try {
            String[] jsonArgs = args == null ? new String[]{} : Arrays.stream(args).map(arg -> {
                try {
                    return mapper.writeValueAsString(arg);
                } catch (Exception e) {
                    return "\"<unserializable>\"";
                }
            }).toArray(String[]::new);

            log.error("🔴 ERROR in {}.{}() with request: {}\nException: {}",
                    className, methodName, Arrays.toString(jsonArgs), ex.getMessage(), ex);
        } catch (Exception e) {
            log.error("🔴 ERROR in {}.{}() with request: {} \nException: {}", className, methodName, args, ex.getMessage(), ex);
        }
    }
}
