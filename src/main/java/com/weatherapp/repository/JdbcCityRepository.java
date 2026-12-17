package com.weatherapp.repository;

import com.weatherapp.db.ConnectionFactory;
import com.weatherapp.exception.DatabaseException;
import com.weatherapp.model.City;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class JdbcCityRepository implements CityRepository {

    private static final Logger log = LoggerFactory.getLogger(JdbcCityRepository.class);

    private static final String FIND_BY_COORDS =
            "SELECT id, name, country, state, lat, lon FROM cities WHERE lat = ? AND lon = ?";
    private static final String INSERT_CITY =
            "INSERT INTO cities (name, country, state, lat, lon) VALUES (?, ?, ?, ?, ?)";
    private static final String INSERT_SELECTION =
            "INSERT INTO city_selections (city_id) VALUES (?)";
    private static final String FIND_LAST =
            "SELECT c.id, c.name, c.country, c.state, c.lat, c.lon "
                    + "FROM city_selections s JOIN cities c ON c.id = s.city_id "
                    + "ORDER BY s.selected_at DESC, s.id DESC LIMIT 1";

    private final ConnectionFactory connectionFactory;

    public JdbcCityRepository(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public City save(City city) {
        try (Connection connection = connectionFactory.getConnection()) {
            Optional<City> existing = findByCoords(connection, city.lat(), city.lon());
            if (existing.isPresent()) {
                return existing.get();
            }
            return insert(connection, city);
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось сохранить город " + city.name(), e);
        }
    }

    @Override
    public void markSelected(City city) {
        if (city.id() == null) {
            throw new IllegalArgumentException("Город должен быть сохранён (id == null)");
        }
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement ps = connection.prepareStatement(INSERT_SELECTION)) {
            ps.setLong(1, city.id());
            ps.executeUpdate();
            log.debug("Зафиксирован выбор города id={}", city.id());
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось сохранить выбор города " + city.name(), e);
        }
    }

    @Override
    public Optional<City> findLastSelected() {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement ps = connection.prepareStatement(FIND_LAST);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? Optional.of(map(rs)) : Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Не удалось прочитать последний выбранный город", e);
        }
    }

    // ---------- внутреннее ----------

    private Optional<City> findByCoords(Connection connection, double lat, double lon) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(FIND_BY_COORDS)) {
            ps.setDouble(1, lat);
            ps.setDouble(2, lon);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    private City insert(Connection connection, City city) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(INSERT_CITY, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, city.name());
            ps.setString(2, city.country());
            ps.setString(3, city.state());
            ps.setDouble(4, city.lat());
            ps.setDouble(5, city.lon());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("БД не вернула id нового города");
                }
                long id = keys.getLong(1);
                log.debug("Город '{}' сохранён с id={}", city.name(), id);
                return new City(id, city.name(), city.country(), city.state(), city.lat(), city.lon());
            }
        }
    }

    private static City map(ResultSet rs) throws SQLException {
        return new City(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("country"),
                rs.getString("state"),
                rs.getDouble("lat"),
                rs.getDouble("lon"));
    }
}