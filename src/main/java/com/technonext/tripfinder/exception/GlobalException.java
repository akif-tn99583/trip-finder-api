package com.technonext.tripfinder.exception;

import com.technonext.tripfinder.constants.status_dictionary.TripSearchStatusDictionary;
import com.technonext.tripfinder.model.dto.response.ApiResponse;
import com.technonext.tripfinder.model.dto.response.ErrorResponse;
import com.technonext.tripfinder.model.dto.response.MetaData;
import com.technonext.tripfinder.utils.DateTimeUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalException {

    @ExceptionHandler(NotFoundException.class)
    private ResponseEntity<ApiResponse<String>> handleGlobalException(NotFoundException ex) {
        log.error("Resource not found exception occurred: {}", ex.getMessage(), ex);
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .status(ex.getErrorCode())
                .message(ex.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiResponse);
    }

    @ExceptionHandler(ExternalServiceUnavailableException.class)
    public ResponseEntity<ApiResponse<Void>> handleExternalServiceUnavailable(ExternalServiceUnavailableException ex) {
        log.error("Service Unavailable: {}", ex.getMessage(), ex);
        ApiResponse<Void> apiResponse = ApiResponse.<Void>builder()
                .status(ex.getErrorCode())
                .message(ex.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build();
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(apiResponse);
    }

    @ExceptionHandler(NoParticipantsFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNoParticipantsFound(NoParticipantsFoundException ex) {
        ApiResponse<Object> apiResponse = ApiResponse.builder()
                .status(ex.getErrorCode())
                .message(ex.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiResponse);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<Object>> handleBadRequest(BadRequestException ex, HttpServletRequest request) {
        log.error("400 Bad Request: {}", ex.getMessage(), ex);
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                TripSearchStatusDictionary.TRIP_SEARCH_PROCESS_FAILED.getStatusCode(),
                request.getRequestURI(),
                null,
                null
        );
    }

    @ExceptionHandler(BusinessValidationException.class)
    public ResponseEntity<ApiResponse<String>> handleBusinessValidationException(BusinessValidationException ex) {
        log.error("Business validation exception: {}", ex.getMessage(), ex);
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .status(ex.getErrorCode())
                .message(ex.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<Object> handleForbidden(ForbiddenException ex) {
        log.error("Forbidden exception: {}", ex.getMessage(), ex);
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .status(ex.getErrorCode())
                .message(ex.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build();
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(apiResponse);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Object> handleUnauthorized(UnauthorizedException ex) {
        log.error("Unauthorized exception: {}", ex.getMessage(), ex);
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .status(ex.getErrorCode())
                .message(ex.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build();
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(apiResponse);
    }

    @ExceptionHandler(TripProcessingException.class)
    public ResponseEntity<ApiResponse<Object>> handleTripExceptions(TripProcessingException ex, HttpServletRequest request) {
        log.error("Trip exception: {}", ex.getMessage(), ex);
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                TripSearchStatusDictionary.TRIP_SEARCH_PROCESS_FAILED.getStatusCode(),
                request.getRequestURI(),
                null,
                null
        );
    }

    @ExceptionHandler(SuggestionServiceProcessException.class)
    public ResponseEntity<Object> handleSuggestionServiceExceptions(SuggestionServiceProcessException ex) {
        log.error("Suggestion service exception: {}", ex.getMessage(), ex);
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .status(ex.getErrorCode())
                .message(ex.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiResponse);
    }

    @ExceptionHandler(UnexpectedRuntimeException.class)
    public ResponseEntity<Object> handleUnexpectedRuntimeException(UnexpectedRuntimeException ex) {
        log.error("Unexpected runtime exception: {}", ex.getMessage(), ex);
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .status(ex.getErrorCode())
                .message(ex.getMessage())
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiResponse);
    }

    /// ------------------------------------
    /// Build-in exception classes handler
    /// ------------------------------------

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<String>> handleGlobalException(RuntimeException ex) {
        log.error("Internal server error: {}", ex.getMessage(), ex);
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.name())
                .message(ex.getMessage())
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<String>> handleValidationException(MethodArgumentNotValidException ex) {
        log.error("Validation error: {}", ex.getMessage(), ex);
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .status(HttpStatus.BAD_REQUEST.name())
                .message(errors.toString())
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiResponse);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<String>> handleMissingParams(MissingServletRequestParameterException ex) {
        log.error("Missing parameter: {}", ex.getParameterName(), ex);
        String message = String.format("Missing required parameter: %s", ex.getParameterName());
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .status(HttpStatus.BAD_REQUEST.name())
                .message(message)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiResponse);
    }

    @ExceptionHandler(MissingPathVariableException.class)
    public ResponseEntity<ApiResponse<String>> handleMissingPathVariable(MissingPathVariableException ex) {
        log.error("Missing path variable: {}", ex.getVariableName(), ex);
        String message = String.format("Missing path variable: %s", ex.getVariableName());
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .status(HttpStatus.BAD_REQUEST.name())
                .message(message)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiResponse);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<String>> handleConstraintViolation(ConstraintViolationException ex) {
        log.error("Constraint violation: {}", ex.getMessage(), ex);
        String message = ex.getConstraintViolations()
                .stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .reduce((s1, s2) -> s1 + ", " + s2)
                .orElse("Validation failed");
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .status(HttpStatus.BAD_REQUEST.name())
                .message(message)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiResponse);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<String>> handleNotFound(ResourceNotFoundException ex) {
        log.error("404 Not Found: {}", ex.getMessage(), ex);
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .status(HttpStatus.NOT_FOUND.name())
                .message(ex.getMessage())
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiResponse);
    }

    private ResponseEntity<ApiResponse<Object>> buildErrorResponse(
            HttpStatus status,
            String message,
            String errorKey,
            String path,
            Map<String, String> errors,
            String entityName) {

        ErrorResponse errorResponse = (errors != null || entityName != null) ?
                ErrorResponse.builder()
                        .fields(errors)
                        .entityName(entityName)
                        .path(path)
                        .build()
                : null;

        return ResponseEntity.status(status)
                .body(ApiResponse.builder()
                        .status(errorKey)
                        .message(message)
                        .data(Collections.emptyList())
                        .errors(errorResponse)
                        .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                        .build());
    }
}
