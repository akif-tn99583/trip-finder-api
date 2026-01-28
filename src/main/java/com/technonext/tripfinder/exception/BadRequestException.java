package com.technonext.tripfinder.exception;

import lombok.Getter;

@Getter
public class BadRequestException extends CommonException {
    public BadRequestException(String errorCode, String message) {
        super(message, errorCode);
    }
}
