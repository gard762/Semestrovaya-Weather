package main.java.com.weatherapp.model;

import java.time.LocalDateTime;

public record ForecastEntry(
        LocalDateTime time,
        double tempMin,
        double tempMax,
        double precipitationMm,
        String description,
        String iconCode) {
}