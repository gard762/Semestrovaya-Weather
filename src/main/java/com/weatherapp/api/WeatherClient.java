package com.weatherapp.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.weatherapp.config.AppConfig;
import com.weatherapp.exception.ApiException;
import com.weatherapp.model.City;
import com.weatherapp.model.CurrentWeather;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;


public class WeatherClient implements WeatherApi {

    private final HttpFetcher fetcher;
    private final String baseUrl;
    private final String apiKey;
    private final String units;
    private final String lang;

    private static final Logger log = (Logger) LoggerFactory.getLogger(WeatherClient.class);

    public WeatherClient(HttpFetcher fetcher, AppConfig config) {
        this.fetcher = fetcher;
        this.baseUrl = config.get("owm.base-url", "https://api.openweathermap.org");
        this.apiKey = config.require("owm.api-key");
        this.units = config.get("owm.units", "metric");
        this.lang = config.get("owm.lang", "ru");
    }

    @Override
    public CurrentWeather getCurrent(City city) {
        String url = baseUrl + "/data/2.5/weather"
                + "?lat=" + UrlUtils.coordinate(city.lat())
                + "&lon=" + UrlUtils.coordinate(city.lon())
                + "&units=" + units
                + "&lang=" + lang
                + "&appid=" + UrlUtils.encode(apiKey);
        CurrentWeather weather = parse(fetcher.get(url));
        log.debug("Получена текущая погода для {}", city.name());
        return weather;
    }

    CurrentWeather parse(String json) {
        JsonNode root = JsonUtils.readTree(json);
        JsonNode main = root.path("main");
        if (main.isMissingNode()) {
            throw new ApiException("В ответе сервера нет данных о погоде");
        }
        JsonNode weather = root.path("weather").path(0);
        double precipitation = root.path("rain").path("1h").asDouble(0)
                + root.path("snow").path("1h").asDouble(0);

        return new CurrentWeather(
                main.path("temp").asDouble(),
                main.path("feels_like").asDouble(),
                main.path("humidity").asDouble(),
                main.path("pressure").asDouble(),
                root.path("wind").path("speed").asDouble(0),
                root.path("wind").path("deg").asInt(0),
                root.path("clouds").path("all").asInt(0),
                precipitation,
                weather.path("description").asText(""),
                weather.path("icon").asText(""));
    }
}