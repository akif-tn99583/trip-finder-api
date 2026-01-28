package com.technonext.tripfinder.exception;

import lombok.Getter;

@Getter
public class BusinessValidationException extends CommonException {
    public BusinessValidationException(String errorCode, String message) {
        super(message, errorCode);
    }
}