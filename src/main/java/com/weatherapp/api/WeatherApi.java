package com.weatherapp.api;

import com.weatherapp.model.City;
import com.weatherapp.model.CurrentWeather;

public interface WeatherApi {

    CurrentWeather getCurrent(City city);
}