package main.java.com.weatherapp.model;

import java.util.List;

public record WeatherReport(
        City city,
        CurrentWeather current,
        double todayMin,
        double todayMax,
        List<DailyForecast> nextDays) {
}