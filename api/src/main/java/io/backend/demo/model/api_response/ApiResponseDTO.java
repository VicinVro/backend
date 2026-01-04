package io.backend.demo.model.api_response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.backend.demo.utils.enums.ApplicationSuccessCode;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Collections;
import java.util.Map;

@Data
@NoArgsConstructor
@ToString
public class ApiResponseDTO<T> {
    private String message;
    private T data;
    private ApplicationSuccessCode applicationCode;

    @JsonIgnore
    private Map<String, String> responseHeaderMap;

    public ApiResponseDTO(String message, T data) {
        this.message = message;
        this.data = data;
        applicationCode = ApplicationSuccessCode.SUCCESS;
        this.responseHeaderMap = Collections.emptyMap();
    }

    public ApiResponseDTO(String message, T data, ApplicationSuccessCode applicationSuccessCode) {
        this.message = message;
        this.data = data;
        this.applicationCode = applicationSuccessCode;
        this.responseHeaderMap = Collections.emptyMap();
    }

    public ApiResponseDTO(T data) {
        this.message = "Api call successful";
        this.data = data;
        this.applicationCode = ApplicationSuccessCode.SUCCESS;
        this.responseHeaderMap = Collections.emptyMap();
    }

    public ApiResponseDTO(T data, Map<String, String> responseHeaderMap) {
        this.message = "Api call successful";
        this.data = data;
        this.applicationCode = ApplicationSuccessCode.SUCCESS;
        this.responseHeaderMap = responseHeaderMap;
    }
}
