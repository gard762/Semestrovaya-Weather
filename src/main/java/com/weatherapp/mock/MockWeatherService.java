package com.weatherapp.mock;

import com.weatherapp.exception.ApiException;
import com.weatherapp.model.City;
import com.weatherapp.model.CurrentWeather;
import com.weatherapp.model.DailyForecast;
import com.weatherapp.model.WeatherReport;
import com.weatherapp.service.WeatherService;

import java.time.LocalDate;
import java.util.List;

public class MockWeatherService implements WeatherService {

    @Override
    public WeatherReport getReport(City city) {
        pause();
        if ("Сбой".equals(city.name())) {
            throw new ApiException("Имитация ошибки сети");
        }
        LocalDate today = LocalDate.now();
        CurrentWeather current = new CurrentWeather(
                4.6, 1.8, 76, 1012, 3.4, 225, 60, 0.8, "небольшой дождь", "10d");
        List<DailyForecast> days = List.of(
                new DailyForecast(today.plusDays(1), 2.1, 7.9, 0.0, "облачно с прояснениями", "03d"),
                new DailyForecast(today.plusDays(2), -1.0, 3.4, 1.5, "небольшой снег", "13d"),
                new DailyForecast(today.plusDays(3), -4.2, 0.3, 0.0, "ясно", "01d"),
                new DailyForecast(today.plusDays(4), 0.0, 5.0, 4.2, "дождь", "10d"));
        return new WeatherReport(city, current, 1.2, 8.3, days);
    }

    private static void pause() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}