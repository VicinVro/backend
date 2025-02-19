package io.backend.demo.model.error;

import io.backend.demo.utils.enums.ApplicationErrorCode;

import java.util.Collections;

public class UnauthorizedException extends CustomException {

    public UnauthorizedException(String customMessage, ApplicationErrorCode errorCode, String explanation) {
        super(customMessage, errorCode, explanation , Collections.emptyMap());
    }

    public UnauthorizedException(String customMessage, ApplicationErrorCode errorCode) {
        super(customMessage, errorCode);
    }
}
