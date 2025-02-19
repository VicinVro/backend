package io.backend.demo.model.error;


import io.backend.demo.utils.enums.ApplicationErrorCode;

import java.util.Collections;

/**
 * Exception to indicate that an entity was not found.
 */
public class NotFoundException extends CustomException {

    public NotFoundException(String customMessage, ApplicationErrorCode errorCode, String explanation) {
        super(customMessage, errorCode, explanation , Collections.emptyMap());
    }

    public NotFoundException(String customMessage, ApplicationErrorCode errorCode) {
        super(customMessage, errorCode);
    }
}
