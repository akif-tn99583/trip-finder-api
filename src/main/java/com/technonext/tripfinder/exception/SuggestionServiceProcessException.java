package com.technonext.tripfinder.exception;

import lombok.Getter;

@Getter
public class SuggestionServiceProcessException extends CommonException {
    public SuggestionServiceProcessException(String errorCode, String message) {
        super(message, errorCode);
    }
}
