package io.backend.demo.helpers;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.backend.demo.utils.enums.profile.UserEducationType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Converter(autoApply = true)
public class UserEducationConverter implements AttributeConverter<Map<UserEducationType, String>, String> {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(Map<UserEducationType, String> userEducation) {
        if (userEducation == null || userEducation.isEmpty()) {
            return "{}"; // Store as empty JSON
        }
        try {
            return objectMapper.writeValueAsString(userEducation);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting UserEducationType Map to JSON", e);
        }
    }

    @Override
    public Map<UserEducationType, String> convertToEntityAttribute(String json) {
        if (json == null || json.isEmpty()) {
            return new HashMap<>(); // Return empty map
        }
        try {
            return objectMapper.readValue(json, objectMapper.getTypeFactory().constructMapType(Map.class, UserEducationType.class, String.class));
        } catch (IOException e) {
            throw new RuntimeException("Error converting JSON to UserEducationType Map", e);
        }
    }
}
