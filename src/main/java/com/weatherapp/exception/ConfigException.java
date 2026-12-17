package main.java.com.weatherapp.exception;

public class ConfigException extends WeatherAppException {

    public ConfigException(String message) {
        super(message);
    }

    public ConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}