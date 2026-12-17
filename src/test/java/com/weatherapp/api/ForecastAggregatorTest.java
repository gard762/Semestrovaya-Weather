package com.weatherapp.api;

import com.weatherapp.model.DailyForecast;
import com.weatherapp.model.ForecastEntry;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ForecastAggregatorTest {

    private final ForecastAggregator aggregator = new ForecastAggregator();

    private static ForecastEntry entry(String time, double min, double max, double precip, String icon) {
        return new ForecastEntry(LocalDateTime.parse(time), min, max, precip, "desc", icon);
    }

    @Test
    void groupsByDate_computesMinMaxAndSumsPrecipitation() {
        List<DailyForecast> days = aggregator.aggregate(List.of(
                entry("2024-05-01T09:00:00", 5, 8, 0.5, "10d"),
                entry("2024-05-01T12:00:00", 7, 12, 1.0, "04d"),
                entry("2024-05-01T21:00:00", 3, 6, 0.0, "01n"),
                entry("2024-05-02T00:00:00", 2, 4, 0.0, "01n")));

        assertEquals(2, days.size());
        DailyForecast first = days.get(0);
        assertEquals(LocalDate.parse("2024-05-01"), first.date());
        assertEquals(3, first.tempMin());
        assertEquals(12, first.tempMax());
        assertEquals(1.5, first.precipitationMm(), 1e-9);
        assertEquals("04d", first.iconCode()); // запись в 12:00
    }

    @Test
    void nightIconIsReplacedByDayIcon() {
        List<DailyForecast> days = aggregator.aggregate(List.of(
                entry("2024-05-02T00:00:00", 2, 4, 0, "10n")));
        assertEquals("10d", days.get(0).iconCode());
    }

    @Test
    void nextDays_excludesTodayAndLimitsCount() {
        List<ForecastEntry> entries = List.of(
                entry("2024-05-01T12:00:00", 1, 2, 0, "01d"),
                entry("2024-05-02T12:00:00", 1, 2, 0, "01d"),
                entry("2024-05-03T12:00:00", 1, 2, 0, "01d"),
                entry("2024-05-04T12:00:00", 1, 2, 0, "01d"),
                entry("2024-05-05T12:00:00", 1, 2, 0, "01d"),
                entry("2024-05-06T12:00:00", 1, 2, 0, "01d"));

        List<DailyForecast> next = aggregator.nextDays(
                aggregator.aggregate(entries), LocalDate.parse("2024-05-01"), 4);

        assertEquals(4, next.size());
        assertEquals(LocalDate.parse("2024-05-02"), next.get(0).date());
        assertEquals(LocalDate.parse("2024-05-05"), next.get(3).date());
    }

    @Test
    void minNeverExceedsMax() {
        List<DailyForecast> days = aggregator.aggregate(List.of(
                entry("2024-05-01T12:00:00", 4, 9, 0, "01d"),
                entry("2024-05-01T15:00:00", 6, 7, 0, "01d")));
        assertTrue(days.get(0).tempMin() <= days.get(0).tempMax());
    }
}