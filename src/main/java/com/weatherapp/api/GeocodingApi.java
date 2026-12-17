package com.weatherapp.api;

import com.weatherapp.model.City;

import java.util.List;

public interface GeocodingApi {

    List<City> search(String query);
}