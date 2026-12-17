package main.java.com.weatherapp.repository;

import main.java.com.weatherapp.model.City;

import java.util.Optional;

public interface CityRepository {

    City save(City city);

    void markSelected(City city);

    Optional<City> findLastSelected();
}