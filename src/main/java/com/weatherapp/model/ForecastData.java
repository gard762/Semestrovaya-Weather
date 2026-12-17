package main.java.com.weatherapp.model;

import java.time.ZoneOffset;
import java.util.List;

public record ForecastData(ZoneOffset zone, List<ForecastEntry> entries) {
}