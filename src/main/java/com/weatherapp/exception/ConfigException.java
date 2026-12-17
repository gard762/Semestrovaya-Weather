package com.weatherapp.exception;

public class ConfigException extends com.weatherapp.exception.WeatherAppException {

    public ConfigException(String message) {
        super(message);
    }

    public ConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}