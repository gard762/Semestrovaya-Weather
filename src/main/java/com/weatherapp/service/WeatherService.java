package com.weatherapp.service;

import com.weatherapp.model.City;
import com.weatherapp.model.WeatherReport;

public interface WeatherService {

    WeatherReport getReport(City city);
}