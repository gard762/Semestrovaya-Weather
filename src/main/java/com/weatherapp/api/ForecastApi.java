package com.weatherapp.api;

import com.weatherapp.model.City;
import com.weatherapp.model.ForecastData;

public interface ForecastApi {

    ForecastData getForecast(City city);
}