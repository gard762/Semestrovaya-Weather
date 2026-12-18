package com.weatherapp.mock;

import com.weatherapp.exception.CityNotFoundException;
import com.weatherapp.model.City;
import com.weatherapp.service.CityService;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MockCityService implements CityService {

    private static final Locale RU = Locale.forLanguageTag("ru");
    private static final List<City> CITIES = List.of(
            new City(1L, "Москва", "RU", "Москва", 55.7558, 37.6173),
            new City(2L, "Минск", "BY", null, 53.9, 27.5667),
            new City(3L, "Мадрид", "ES", null, 40.4168, -3.7038),
            new City(4L, "Лондон", "GB", "England", 51.5073, -0.1276),
            new City(5L, "Лиссабон", "PT", null, 38.7223, -9.1393),
            new City(6L, "Париж", "FR", null, 48.8566, 2.3522),
            new City(99L, "Сбой", "XX", null, 0, 0)); // для проверки ошибки API

    private volatile City last;

    @Override
    public List<City> suggest(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String q = query.trim().toLowerCase(RU);
        return CITIES.stream()
                .filter(c -> c.name().toLowerCase(RU).contains(q))
                .limit(5)
                .toList();
    }

    @Override
    public City findFirst(String query) {
        List<City> found = suggest(query);
        if (found.isEmpty()) {
            throw new CityNotFoundException("Город «" + query + "» не найден");
        }
        return found.get(0);
    }

    @Override
    public void select(City city) {
        last = city;
    }

    @Override
    public Optional<City> getLastCity() {
        return Optional.ofNullable(last);
    }
}