package com.weatherapp.service;

import com.weatherapp.api.ForecastAggregator;
import com.weatherapp.api.ForecastApi;
import com.weatherapp.api.WeatherApi;
import com.weatherapp.exception.ApiException;
import com.weatherapp.exception.CityNotFoundException;
import com.weatherapp.model.City;
import com.weatherapp.model.CurrentWeather;
import com.weatherapp.model.DailyForecast;
import com.weatherapp.model.ForecastData;
import com.weatherapp.model.WeatherReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

public class WeatherServiceImpl implements WeatherService {

    private static final Logger log = LoggerFactory.getLogger(WeatherServiceImpl.class);
    private static final int FORECAST_DAYS = 4;

    private final WeatherApi weatherApi;
    private final ForecastApi forecastApi;
    private final ForecastAggregator aggregator;
    private final Clock clock;

    public WeatherServiceImpl(WeatherApi weatherApi, ForecastApi forecastApi,
                              ForecastAggregator aggregator, Clock clock) {
        this.weatherApi = weatherApi;
        this.forecastApi = forecastApi;
        this.aggregator = aggregator;
        this.clock = clock;
    }

    @Override
    public WeatherReport getReport(City city) {
        try {
            CurrentWeather current = weatherApi.getCurrent(city);
            ForecastData forecast = forecastApi.getForecast(city);

            LocalDate today = LocalDate.now(clock.withZone(forecast.zone()));
            List<DailyForecast> daily = aggregator.aggregate(forecast.entries());

            double min = current.temp();
            double max = current.temp();
            for (DailyForecast day : daily) {
                if (day.date().equals(today)) {
                    min = Math.min(min, day.tempMin());
                    max = Math.max(max, day.tempMax());
                }
            }

            List<DailyForecast> nextDays = aggregator.nextDays(daily, today, FORECAST_DAYS);
            if (nextDays.size() < FORECAST_DAYS) {
                log.warn("Для города {} получено только {} дн. прогноза", city.name(), nextDays.size());
            }
            log.debug("Прогноз для {} собран", city.displayName());
            return new WeatherReport(city, current, min, max, nextDays);
        } catch (ApiException e) {
            if (e.getStatusCode() == 404) {
                throw new CityNotFoundException("Для города «" + city.name() + "» нет данных о погоде", e);
            }
            throw e;
        }
    }
}