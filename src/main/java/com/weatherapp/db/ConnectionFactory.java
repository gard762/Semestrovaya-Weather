package com.weatherapp.db;

import com.weatherapp.config.AppConfig;
import com.weatherapp.exception.DatabaseException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

    private final String url;
    private final String user;
    private final String password;

    public ConnectionFactory(AppConfig config) {
        this(config.get("db.url", "jdbc:h2:./data/weather"),
                config.get("db.user", "sa"),
                config.get("db.password", ""));
    }

    public ConnectionFactory(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public Connection getConnection() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось подключиться к базе данных", e);
        }
    }
}