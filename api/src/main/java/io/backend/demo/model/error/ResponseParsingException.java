package io.backend.demo.model.error;


import io.backend.demo.utils.enums.ApplicationErrorCode;

import java.util.Collections;

/**
 * Exception to indicate that an entity was not found.
 */
public class ResponseParsingException extends CustomException {

    public ResponseParsingException(String customMessage, ApplicationErrorCode errorCode, String explanation) {
        super(customMessage, errorCode, explanation, Collections.emptyMap());
    }

    public ResponseParsingException(String customMessage, ApplicationErrorCode errorCode) {
        super(customMessage, errorCode);
    }
}
