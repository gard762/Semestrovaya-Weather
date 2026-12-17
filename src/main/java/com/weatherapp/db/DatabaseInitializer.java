package com.weatherapp.db;

import com.weatherapp.exception.DatabaseException;
import org.h2.tools.RunScript;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseInitializer {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);
    private static final String SCHEMA_RESOURCE = "/db/schema.sql";

    private final ConnectionFactory connectionFactory;

    public DatabaseInitializer(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void init() {
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream(SCHEMA_RESOURCE)) {
            if (in == null) {
                throw new DatabaseException("Не найден скрипт " + SCHEMA_RESOURCE);
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8);
                 Connection connection = connectionFactory.getConnection()) {
                RunScript.execute(connection, reader);
                log.info("База данных инициализирована");
            }
        } catch (IOException | SQLException e) {
            log.error("Ошибка инициализации базы данных", e);
            throw new DatabaseException("Не удалось инициализировать базу данных", e);
        }
    }
}