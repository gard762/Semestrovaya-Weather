package main.java.com.weatherapp.model;

public record CurrentWeather(
        double temp,
        double feelsLike,
        double humidity,
        double pressure,
        double windSpeed,
        int windDeg,
        int clouds,
        double precipitationMm,
        String description,
        String iconCode) {
}