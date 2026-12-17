package main.java.com.weatherapp.model;

import java.time.LocalDate;

public record DailyForecast(
        LocalDate date,
        double tempMin,
        double tempMax,
        double precipitationMm,
        String description,
        String iconCode) {
}