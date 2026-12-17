package com.weatherapp.api;

import com.weatherapp.exception.ApiException;
import com.weatherapp.model.CurrentWeather;
import com.weatherapp.testutil.TestSupport;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WeatherClientTest {

    private WeatherClient clientReturning(String json) {
        return new WeatherClient(url -> json, TestSupport.config());
    }

    @Test
    void parsesRealFixture() {
        CurrentWeather w = clientReturning(TestSupport.read("weather_london.json")).parse(
                TestSupport.read("weather_london.json"));

        assertTrue(w.humidity() >= 0 && w.humidity() <= 100);
        assertTrue(w.pressure() > 800);
        assertFalse(w.iconCode().isBlank());
        assertTrue(w.precipitationMm() >= 0);
    }

    @Test
    void missingRainSnowAndWindDeg_defaultToZero() {
        String json = """
                {"weather":[{"description":"ясно","icon":"01d"}],
                 "main":{"temp":10.5,"feels_like":9.0,"humidity":70,"pressure":1012},
                 "wind":{"speed":3.2},
                 "clouds":{"all":5}}
                """;
        CurrentWeather w = clientReturning(json).parse(json);

        assertEquals(10.5, w.temp());
        assertEquals(0.0, w.precipitationMm());
        assertEquals(0, w.windDeg());
        assertEquals("01d", w.iconCode());
    }

    @Test
    void rainAndSnowAreSummed() {
        String json = """
                {"weather":[{"description":"снег с дождём","icon":"13d"}],
                 "main":{"temp":0.5,"feels_like":-2,"humidity":90,"pressure":1000},
                 "wind":{"speed":5,"deg":180},"clouds":{"all":100},
                 "rain":{"1h":1.2},"snow":{"1h":0.8}}
                """;
        assertEquals(2.0, clientReturning(json).parse(json).precipitationMm(), 1e-9);
    }

    @Test
    void responseWithoutMain_throwsApiException() {
        assertThrows(ApiException.class, () -> clientReturning("{}").parse("{}"));
    }
}