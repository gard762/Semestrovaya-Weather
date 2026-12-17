package com.weatherapp.repository;

import com.weatherapp.db.ConnectionFactory;
import com.weatherapp.db.DatabaseInitializer;
import com.weatherapp.model.City;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JdbcCityRepositoryTest {

    private JdbcCityRepository repository;

    @BeforeEach
    void setUp() {
        // уникальная in-memory БД на каждый тест
        ConnectionFactory factory = new ConnectionFactory(
                "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", "");
        new DatabaseInitializer(factory).init();
        repository = new JdbcCityRepository(factory);
    }

    private static City city(String name, double lat, double lon) {
        return new City(null, name, "GB", null, lat, lon);
    }

    @Test
    void save_assignsId() {
        City saved = repository.save(city("London", 51.5, -0.12));
        assertNotNull(saved.id());
        assertEquals("London", saved.name());
        assertNull(saved.state());
    }

    @Test
    void save_sameCoordinates_returnsExistingCity() {
        City first = repository.save(city("London", 51.5, -0.12));
        City second = repository.save(city("London", 51.5, -0.12));
        assertEquals(first.id(), second.id());
    }

    @Test
    void findLastSelected_emptyDatabase_returnsEmpty() {
        assertTrue(repository.findLastSelected().isEmpty());
    }

    @Test
    void findLastSelected_returnsMostRecentSelection() {
        City london = repository.save(city("London", 51.5, -0.12));
        City paris = repository.save(city("Paris", 48.85, 2.35));

        repository.markSelected(london);
        repository.markSelected(paris);
        assertEquals("Paris", repository.findLastSelected().orElseThrow().name());

        repository.markSelected(london);
        Optional<City> last = repository.findLastSelected();
        assertEquals("London", last.orElseThrow().name());
    }

    @Test
    void markSelected_cityWithoutId_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> repository.markSelected(city("X", 1, 1)));
    }
}