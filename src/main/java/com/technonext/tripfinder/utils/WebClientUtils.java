package com.technonext.tripfinder.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.tripfinder.config.ExternalServiceProperties;
import com.technonext.tripfinder.exception.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Map;

import static com.technonext.tripfinder.constants.status_dictionary.GlobalErrorStatusDictionary.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebClientUtils {

    private final WebClient.Builder webClientBuilder;
    private final ExternalServiceProperties externalServiceProperties;

    public <T> T request(
            String serviceName,
            String endpointKey,
            Map<String, String> pathVariables,
            Map<String, String> queryParams,
            Object requestBody,
            HttpMethod method,
            ParameterizedTypeReference<T> responseType,
            String token,
            String secretKey) {
        try {
            URI uri = buildUri(serviceName, endpointKey, pathVariables, queryParams);
            log.info("Request URI for {}: {}", serviceName, uri);
            WebClient.RequestBodySpec requestSpec = webClientBuilder.build()
                    .method(method)
                    .uri(uri)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json");

            if (token != null && !token.isEmpty()) {
                requestSpec = requestSpec.header("Authorization", token);
            }

            if (secretKey != null && !secretKey.isEmpty()) {
                requestSpec = requestSpec.header("Secret-Key", secretKey);
            }

            WebClient.ResponseSpec responseSpec = (method == HttpMethod.GET || requestBody == null)
                    ? requestSpec.retrieve()
                    : requestSpec.bodyValue(requestBody).retrieve();

            return responseSpec.bodyToMono(responseType).block();

        } catch (WebClientResponseException.BadRequest e) {
            throw new BadRequestException(
                    BAD_REQUEST.getStatusCode(),
                    BAD_REQUEST.getMessage()
                            + ". Service: " + serviceName
                            + ". Ex: " + extractErrorMessage(e.getResponseBodyAsString()));
        } catch (WebClientResponseException.Unauthorized e) { // 401
            throw new UnauthorizedException(
                    UNAUTHORIZED.getStatusCode(),
                    UNAUTHORIZED.getMessage()
                            + ". Service: " + serviceName
                            + ". Ex: " + extractErrorMessage(e.getResponseBodyAsString())
            );
        } catch (WebClientResponseException.Forbidden e) { // 403
            throw new ForbiddenException(
                    FORBIDDEN.getStatusCode(),
                    FORBIDDEN.getMessage()
                            + ". Service: " + serviceName
                            + ". Ex: " + extractErrorMessage(e.getResponseBodyAsString())
            );
        } catch (WebClientResponseException.NotFound e) {
            throw new NotFoundException(
                    DATA_NOT_FOUND.getStatusCode(),
                    DATA_NOT_FOUND.getMessage()
                            + ". Endpoint: " + endpointKey
                            + ". Service: " + serviceName
                            + ". Ex: " + extractErrorMessage(e.getResponseBodyAsString())
            );
        } catch (WebClientResponseException.InternalServerError e) { //500
            throw new ExternalServiceUnavailableException(
                    SERVICE_UNAVAILABLE.getStatusCode(),
                    SERVICE_UNAVAILABLE.getMessage()
                            + ". Service: " + serviceName
                            + ". Ex: " + extractErrorMessage(e.getResponseBodyAsString())
            );
        } catch (WebClientResponseException e) {
            throw new UnexpectedRuntimeException(
                    RUN_TIME_ERROR.getStatusCode(),
                    RUN_TIME_ERROR.getMessage()
                            + ". Service: " + serviceName
                            + ". Ex: " + extractErrorMessage(e.getResponseBodyAsString())
            );
        } catch (HttpMessageNotReadableException e) {
            throw new BadRequestException(
                    BAD_REQUEST.getStatusCode(),
                    BAD_REQUEST.getMessage()
                            + ". Service: " + serviceName
                            + ". Ex: " + e.getMessage()
            );
        } catch (Exception e) {
            throw new ExternalServiceUnavailableException(
                    EXTERNAL_SERVICE_UNAVAILABLE_ERROR.getStatusCode(),
                    EXTERNAL_SERVICE_UNAVAILABLE_ERROR.getMessage()
                            + ". Service: " + serviceName
                            + ". Ex: " + extractErrorMessage(e.getMessage())
            );
        }

    }

    private URI buildUri(
            String serviceName,
            String endpointKey,
            Map<String, String> pathVariables,
            Map<String, String> queryParams
    ) {

        String endpoint = externalServiceProperties.getFullUrl(serviceName, endpointKey);

        if (pathVariables != null) {
            for (Map.Entry<String, String> entry : pathVariables.entrySet()) {
                endpoint = endpoint.replace("{" + entry.getKey() + "}", entry.getValue());
            }
        }

        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(endpoint);

        if (queryParams != null && !queryParams.isEmpty()) {
            queryParams.forEach(builder::queryParam);
        }

        return builder.build().toUri();
    }

    private String extractErrorMessage(String rawMessage) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(rawMessage);
            if (root.has("message")) {
                return root.get("message").asText();
            }
        } catch (Exception ignore) {
        }

        return rawMessage;
    }
}
