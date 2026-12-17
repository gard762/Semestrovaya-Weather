package com.weatherapp.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.weatherapp.config.AppConfig;
import com.weatherapp.exception.ApiException;
import com.weatherapp.model.City;
import com.weatherapp.model.ForecastData;
import com.weatherapp.model.ForecastEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

public class ForecastClient implements ForecastApi {

    private final HttpFetcher fetcher;
    private final String baseUrl;
    private final String apiKey;
    private final String units;
    private final String lang;

    private static final Logger log = LoggerFactory.getLogger(ForecastClient.class);

    public ForecastClient(HttpFetcher fetcher, AppConfig config) {
        this.fetcher = fetcher;
        this.baseUrl = config.get("owm.base-url", "https://api.openweathermap.org");
        this.apiKey = config.require("owm.api-key");
        this.units = config.get("owm.units", "metric");
        this.lang = config.get("owm.lang", "ru");
    }

    @Override
    public ForecastData getForecast(City city) {
        String url = baseUrl + "/data/2.5/forecast"
                + "?lat=" + UrlUtils.coordinate(city.lat())
                + "&lon=" + UrlUtils.coordinate(city.lon())
                + "&units=" + units
                + "&lang=" + lang
                + "&appid=" + UrlUtils.encode(apiKey);
        ForecastData data = parse(fetcher.get(url));
        log.debug("Получен прогноз для {}: {} записей", city.name(), data.entries().size());
        return data;
    }

    ForecastData parse(String json) {
        JsonNode root = JsonUtils.readTree(json);
        JsonNode list = root.path("list");
        if (!list.isArray() || list.isEmpty()) {
            throw new ApiException("Сервер вернул пустой прогноз");
        }
        ZoneOffset zone = ZoneOffset.ofTotalSeconds(root.path("city").path("timezone").asInt(0));

        List<ForecastEntry> entries = new ArrayList<>();
        for (JsonNode node : list) {
            JsonNode weather = node.path("weather").path(0);
            double precipitation = node.path("rain").path("3h").asDouble(0)
                    + node.path("snow").path("3h").asDouble(0);
            entries.add(new ForecastEntry(
                    LocalDateTime.ofEpochSecond(node.path("dt").asLong(), 0, zone),
                    node.path("main").path("temp_min").asDouble(),
                    node.path("main").path("temp_max").asDouble(),
                    precipitation,
                    weather.path("description").asText(""),
                    weather.path("icon").asText("")));
        }
        return new ForecastData(zone, entries);
    }
}