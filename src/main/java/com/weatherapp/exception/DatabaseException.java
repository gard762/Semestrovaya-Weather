package main.java.com.weatherapp.exception;

public class DatabaseException extends WeatherAppException {

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}