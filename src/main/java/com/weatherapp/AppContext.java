package com.weatherapp;

import com.weatherapp.api.ForecastAggregator;
import com.weatherapp.api.ForecastClient;
import com.weatherapp.api.GeocodingClient;
import com.weatherapp.api.HttpFetcher;
import com.weatherapp.api.JdkHttpFetcher;
import com.weatherapp.api.WeatherClient;
import com.weatherapp.config.AppConfig;
import com.weatherapp.db.ConnectionFactory;
import com.weatherapp.db.DatabaseInitializer;
import com.weatherapp.repository.CityRepository;
import com.weatherapp.repository.JdbcCityRepository;
import com.weatherapp.service.CityService;
import com.weatherapp.service.CityServiceImpl;
import com.weatherapp.service.WeatherService;
import com.weatherapp.service.WeatherServiceImpl;

import java.time.Clock;

public final class AppContext {

    private final CityService cityService;
    private final WeatherService weatherService;

    public AppContext(AppConfig config) {
        HttpFetcher fetcher = new JdkHttpFetcher(config);

        ConnectionFactory connectionFactory = new ConnectionFactory(config);
        new DatabaseInitializer(connectionFactory).init();
        CityRepository repository = new JdbcCityRepository(connectionFactory);

        this.cityService = new CityServiceImpl(new GeocodingClient(fetcher, config), repository);
        this.weatherService = new WeatherServiceImpl(
                new WeatherClient(fetcher, config),
                new ForecastClient(fetcher, config),
                new ForecastAggregator(),
                Clock.systemUTC());
    }

    public static AppContext create() {
        return new AppContext(AppConfig.load());
    }

    public CityService cityService() {
        return cityService;
    }

    public WeatherService weatherService() {
        return weatherService;
    }
}