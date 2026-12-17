package com.weatherapp.service;

import com.weatherapp.api.GeocodingApi;
import com.weatherapp.exception.CityNotFoundException;
import com.weatherapp.model.City;
import com.weatherapp.repository.CityRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CityServiceImplTest {

    @Mock GeocodingApi geocoding;
    @Mock CityRepository repository;
    @InjectMocks CityServiceImpl service;

    private static final City LONDON = new City(null, "London", "GB", null, 51.5, -0.12);

    @Test
    void suggest_blankQuery_returnsEmptyWithoutCallingApi() {
        assertTrue(service.suggest("  ").isEmpty());
        verifyNoInteractions(geocoding);
    }

    @Test
    void suggest_trimsQueryAndDelegates() {
        when(geocoding.search("Lon")).thenReturn(List.of(LONDON));
        assertEquals(List.of(LONDON), service.suggest("  Lon "));
    }

    @Test
    void findFirst_noResults_throwsCityNotFound() {
        when(geocoding.search("Asdfgh")).thenReturn(List.of());
        assertThrows(CityNotFoundException.class, () -> service.findFirst("Asdfgh"));
    }

    @Test
    void select_savesThenMarksSelected() {
        City saved = new City(7L, "London", "GB", null, 51.5, -0.12);
        when(repository.save(LONDON)).thenReturn(saved);

        service.select(LONDON);

        InOrder order = inOrder(repository);
        order.verify(repository).save(LONDON);
        order.verify(repository).markSelected(saved);
    }
}