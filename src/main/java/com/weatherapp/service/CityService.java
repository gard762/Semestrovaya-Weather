package main.java.com.weatherapp.service;

import main.java.com.weatherapp.model.City;

import java.util.List;
import java.util.Optional;

public interface CityService {

    List<City> suggest(String query);

    City findFirst(String query);

    void select(City city);

    Optional<City> getLastCity();
}