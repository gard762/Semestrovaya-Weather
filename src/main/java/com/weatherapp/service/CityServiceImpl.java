package com.weatherapp.service;

import com.weatherapp.api.GeocodingApi;
import com.weatherapp.exception.CityNotFoundException;
import com.weatherapp.model.City;
import com.weatherapp.repository.CityRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class CityServiceImpl implements CityService {

    private static final Logger log = LoggerFactory.getLogger(CityServiceImpl.class);

    private final GeocodingApi geocoding;
    private final CityRepository repository;

    public CityServiceImpl(GeocodingApi geocoding, CityRepository repository) {
        this.geocoding = geocoding;
        this.repository = repository;
    }

    @Override
    public List<City> suggest(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return geocoding.search(query.trim());
    }

    @Override
    public City findFirst(String query) {
        List<City> found = suggest(query);
        if (found.isEmpty()) {
            log.warn("Город не найден: '{}'", query);
            throw new CityNotFoundException("Город «" + query + "» не найден");
        }
        return found.get(0);
    }

    @Override
    public void select(City city) {
        City saved = repository.save(city);
        repository.markSelected(saved);
        log.info("Выбран город: {}", saved.displayName());
    }

    @Override
    public Optional<City> getLastCity() {
        return repository.findLastSelected();
    }
}