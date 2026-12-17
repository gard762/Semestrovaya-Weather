package main.java.com.weatherapp.exception;

public class CityNotFoundException extends WeatherAppException {

    public CityNotFoundException(String message) {
        super(message);
    }

    public CityNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}