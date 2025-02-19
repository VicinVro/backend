package io.backend.demo.controller.advice;


import com.fasterxml.jackson.databind.ObjectMapper;
import io.backend.demo.model.api_response.ApiResponseDTO;
import io.backend.demo.model.error.ResponseParsingException;
import io.backend.demo.utils.enums.ApplicationErrorCode;
import io.backend.demo.utils.enums.ApplicationSuccessCode;

import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice(basePackages = "io.backend.demo.controller")
public class ApiResponseAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return !ResponseEntity.class.isAssignableFrom(returnType.getParameterType());
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter methodParameter, MediaType mediaType, Class<? extends HttpMessageConverter<?>> converterType, ServerHttpRequest request, ServerHttpResponse response) {
        ObjectMapper objectMapper = new ObjectMapper();
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> responseMap = new HashMap<>();

        try {
            if (body instanceof ApiResponseDTO) {
                ApiResponseDTO<?> apiResponse = (ApiResponseDTO<?>) body;
                responseMap.put("message", apiResponse.getMessage());
                responseMap.put("data", apiResponse.getData());
                responseMap.put("applicationCode", apiResponse.getApplicationCode());
                for (Map.Entry<String, String> entry : apiResponse.getResponseHeaderMap().entrySet()) {
                    response.getHeaders().add(entry.getKey(), entry.getValue());
                }
            } else {
                if (body instanceof String) {

                    responseMap.put("data", body);  // Presuming String is a simple message
                    responseMap.put("applicationCode", ApplicationSuccessCode.SUCCESS);
                    responseMap.put("message", "Api executed successfully");
                    String jsonResponse = objectMapper.writeValueAsString(responseMap);
                    return jsonResponse;
                } else {
                    responseMap.put("applicationCode", ApplicationSuccessCode.SUCCESS);
                    responseMap.put("message", "Api executed successfully");
                    responseMap.put("data", body);
                }
            }
            return responseMap;
        } catch (Exception e) {
            e.printStackTrace();
            throw new ResponseParsingException("Unable to parse API response due to " + e.getMessage(), ApplicationErrorCode.RESPONSE_PARSING_ERROR);
        }
    }
}