package com.technonext.tripfinder.exception;

import lombok.Getter;

@Getter
public class NotFoundException extends CommonException {
    public NotFoundException(String errorCode, String message) {
        super(message, errorCode);
    }
}
