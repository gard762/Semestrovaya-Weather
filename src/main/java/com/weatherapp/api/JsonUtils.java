package com.weatherapp.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.weatherapp.exception.ApiException;

public final class JsonUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper(); // потокобезопасен после настройки

    private JsonUtils() {
    }

    public static JsonNode readTree(String json) {
        try {
            return MAPPER.readTree(json);
        } catch (JsonProcessingException e) {
            throw new ApiException("Сервер вернул некорректный JSON", e);
        }
    }
}