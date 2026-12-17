package com.weatherapp.service;

import com.weatherapp.api.ForecastAggregator;
import com.weatherapp.api.ForecastApi;
import com.weatherapp.api.WeatherApi;
import com.weatherapp.exception.ApiException;
import com.weatherapp.exception.CityNotFoundException;
import com.weatherapp.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WeatherServiceImplTest {

    private static final City CITY = new City(1L, "London", "GB", null, 51.5, -0.12);

    @Mock WeatherApi weatherApi;
    @Mock ForecastApi forecastApi;
    WeatherServiceImpl service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2024-05-01T12:00:00Z"), ZoneOffset.UTC);
        service = new WeatherServiceImpl(weatherApi, forecastApi, new ForecastAggregator(), clock);
    }

    private static CurrentWeather current(double temp) {
        return new CurrentWeather(temp, temp, 50, 1010, 2, 90, 20, 0, "ясно", "01d");
    }

    private static ForecastEntry entry(String time, double min, double max) {
        return new ForecastEntry(LocalDateTime.parse(time), min, max, 0, "ясно", "01d");
    }

    @Test
    void buildsReport_withTodayMinMaxAndFourNextDays() {
        List<ForecastEntry> entries = new ArrayList<>();
        entries.add(entry("2024-05-01T15:00:00", 3, 6));
        for (int day = 2; day <= 6; day++) {
            entries.add(entry("2024-05-0" + day + "T12:00:00", 8, 14));
        }
        when(weatherApi.getCurrent(CITY)).thenReturn(current(4.0));
        when(forecastApi.getForecast(CITY)).thenReturn(new ForecastData(ZoneOffset.UTC, entries));

        WeatherReport report = service.getReport(CITY);

        assertEquals(3, report.todayMin());
        assertEquals(6, report.todayMax());
        assertEquals(4, report.nextDays().size());
        assertEquals(LocalDate.parse("2024-05-02"), report.nextDays().get(0).date());
    }

    @Test
    void noForecastForToday_usesCurrentTemperature() {
        when(weatherApi.getCurrent(CITY)).thenReturn(current(7.5));
        when(forecastApi.getForecast(CITY)).thenReturn(new ForecastData(ZoneOffset.UTC,
                List.of(entry("2024-05-02T12:00:00", 1, 2))));

        WeatherReport report = service.getReport(CITY);

        assertEquals(7.5, report.todayMin());
        assertEquals(7.5, report.todayMax());
    }

    @Test
    void http404_isConvertedToCityNotFound() {
        when(weatherApi.getCurrent(CITY)).thenThrow(new ApiException("not found", 404));
        assertThrows(CityNotFoundException.class, () -> service.getReport(CITY));
    }

    @Test
    void otherApiErrors_arePropagated() {
        when(weatherApi.getCurrent(CITY)).thenThrow(new ApiException("limit", 429));
        ApiException e = assertThrows(ApiException.class, () -> service.getReport(CITY));
        assertEquals(429, e.getStatusCode());
    }
}