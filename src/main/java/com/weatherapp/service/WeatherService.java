package main.java.com.weatherapp.service;

import main.java.com.weatherapp.model.City;
import main.java.com.weatherapp.model.WeatherReport;

public interface WeatherService {

    WeatherReport getReport(City city);
}