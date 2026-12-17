package com.weatherapp.api;

import com.weatherapp.model.DailyForecast;
import com.weatherapp.model.ForecastData;
import com.weatherapp.testutil.TestSupport;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ForecastClientTest {

    private final ForecastClient client = new ForecastClient(url -> "", TestSupport.config());

    @Test
    void realFixture_gives40Entries_andFourNextDays() {
        ForecastData data = client.parse(TestSupport.read("forecast_london.json"));
        assertEquals(40, data.entries().size());

        ForecastAggregator aggregator = new ForecastAggregator();
        List<DailyForecast> daily = aggregator.aggregate(data.entries());
        LocalDate today = data.entries().get(0).time().toLocalDate();
        List<DailyForecast> next = aggregator.nextDays(daily, today, 4);

        assertEquals(4, next.size());
        for (int i = 1; i < next.size(); i++) {
            assertTrue(next.get(i).date().isAfter(next.get(i - 1).date()));
        }
        next.forEach(d -> assertTrue(d.tempMin() <= d.tempMax()));
    }

    @Test
    void timezoneOffsetMovesEntryToNextLocalDay() {
        String json = """
                {"list":[{"dt":1700000000,"main":{"temp_min":5.1,"temp_max":6.2},
                          "weather":[{"description":"дождь","icon":"10n"}],"rain":{"3h":0.5}}],
                 "city":{"timezone":7200}}
                """;
        ForecastData data = client.parse(json);

        assertEquals(ZoneOffset.ofHours(2), data.zone());
        assertEquals(LocalDate.parse("2023-11-15"), data.entries().get(0).time().toLocalDate());
        assertEquals(0.5, data.entries().get(0).precipitationMm());
    }

    @Test
    void missingRainAndSnow_meansZero() {
        String json = """
                {"list":[{"dt":1700000000,"main":{"temp_min":1,"temp_max":2},
                          "weather":[{"description":"ясно","icon":"01d"}]}],
                 "city":{"timezone":0}}
                """;
        assertEquals(0.0, client.parse(json).entries().get(0).precipitationMm());
    }
}