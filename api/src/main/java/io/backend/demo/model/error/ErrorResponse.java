package io.backend.demo.model.error;

import io.backend.demo.utils.enums.ApplicationErrorCode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    private String message;
    private int httpErrorCode;
    private ApplicationErrorCode code;
    private String explanation;
    private Map<String, String> additionalInfo;
}
