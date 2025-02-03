package io.backend.demo.model.error;

import io.backend.demo.utils.enums.ApplicationErrorCode;
import lombok.Getter;
import lombok.Setter;

import java.util.Collections;
import java.util.Map;

@Getter
@Setter
public class CustomException extends RuntimeException {
    private final String customMessage;
    private final ApplicationErrorCode errorCode;
    private final String explanation;
    private final Map<String, String> additionalInfo;

    /**
     * Constructor for CustomException with an explanation.
     *
     * @param customMessage Custom message for the exception.
     * @param errorCode     Error code associated with the exception.
     * @param explanation   Detailed explanation of the exception.
     */
    public CustomException(String customMessage, ApplicationErrorCode errorCode, String explanation, Map<String, String> additionalInfo) {
        super(customMessage); // Store the custom message as the exception message
        this.customMessage = customMessage;
        this.additionalInfo = additionalInfo;
        this.errorCode = errorCode;
        this.explanation = explanation;
    }

    public CustomException(String customMessage, ApplicationErrorCode errorCode, Map<String, String> additionalInfo) {
        this(customMessage, errorCode, "No detailed explanation available.", additionalInfo);
    }

    public CustomException(String customMessage, ApplicationErrorCode errorCode) {
        this(customMessage, errorCode, "No detailed explanation available.", Collections.emptyMap());
    }

}
