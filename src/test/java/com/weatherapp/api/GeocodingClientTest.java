package com.weatherapp.api;

import com.weatherapp.model.City;
import com.weatherapp.testutil.TestSupport;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class GeocodingClientTest {

    @Test
    void parsesRealFixture() {
        String json = TestSupport.read("geocoding_london.json");
        GeocodingClient client = new GeocodingClient(url -> json, TestSupport.config());

        List<City> cities = client.search("London");

        assertFalse(cities.isEmpty());
        assertTrue(cities.size() <= 5);
        City first = cities.get(0);
        assertFalse(first.name().isBlank());
        assertFalse(first.country().isBlank());
        assertTrue(Math.abs(first.lat()) <= 90);
    }

    @Test
    void missingStateIsNull_andRussianLocalNameIsPreferred() {
        String json = """
                [{"name":"Moscow","local_names":{"ru":"Москва"},"lat":55.75,"lon":37.61,"country":"RU"}]
                """;
        GeocodingClient client = new GeocodingClient(url -> json, TestSupport.config());

        City city = client.search("Moscow").get(0);

        assertEquals("Москва", city.name());
        assertNull(city.state());
    }

    @Test
    void blankQuery_doesNotCallNetwork() {
        GeocodingClient client = new GeocodingClient(
                url -> { throw new AssertionError("сеть не должна вызываться"); }, TestSupport.config());

        assertTrue(client.search("   ").isEmpty());
        assertTrue(client.search(null).isEmpty());
    }

    @Test
    void queryIsUrlEncoded() {
        AtomicReference<String> captured = new AtomicReference<>();
        GeocodingClient client = new GeocodingClient(url -> {
            captured.set(url);
            return "[]";
        }, TestSupport.config());

        client.search("Санкт Петербург");

        assertFalse(captured.get().contains("Санкт"));
        assertFalse(captured.get().contains(" "));
        assertTrue(captured.get().contains("limit=5"));
    }
}