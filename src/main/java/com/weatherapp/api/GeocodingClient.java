package com.weatherapp.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.weatherapp.config.AppConfig;
import com.weatherapp.exception.ApiException;
import com.weatherapp.model.City;

import java.util.ArrayList;
import java.util.List;

public class GeocodingClient implements GeocodingApi {

    private static final int LIMIT = 5;

    private final HttpFetcher fetcher;
    private final String baseUrl;
    private final String apiKey;
    private final String lang;

    public GeocodingClient(HttpFetcher fetcher, AppConfig config) {
        this.fetcher = fetcher;
        this.baseUrl = config.get("owm.base-url", "https://api.openweathermap.org");
        this.apiKey = config.require("owm.api-key");
        this.lang = config.get("owm.lang", "ru");
    }

    @Override
    public List<City> search(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String url = baseUrl + "/geo/1.0/direct"
                + "?q=" + UrlUtils.encode(query.trim())
                + "&limit=" + LIMIT
                + "&appid=" + UrlUtils.encode(apiKey);
        return parse(fetcher.get(url));
    }

    List<City> parse(String json) {
        JsonNode root = JsonUtils.readTree(json);
        if (!root.isArray()) {
            throw new ApiException("Неожиданный ответ геокодера");
        }
        List<City> cities = new ArrayList<>();
        for (JsonNode node : root) {
            cities.add(new City(
                    null,
                    localizedName(node),
                    node.path("country").asText(""),
                    node.hasNonNull("state") ? node.get("state").asText() : null,
                    node.path("lat").asDouble(),
                    node.path("lon").asDouble()));
        }
        return cities;
    }

    private String localizedName(JsonNode node) {
        JsonNode local = node.path("local_names").path(lang);
        return local.isTextual() ? local.asText() : node.path("name").asText();
    }
}