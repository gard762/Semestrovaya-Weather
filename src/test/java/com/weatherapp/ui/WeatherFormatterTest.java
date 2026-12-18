package com.weatherapp.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WeatherFormatterTest {

    @Test
    void temp_addsPlusForPositive_andHandlesZero() {
        assertEquals("+5 °C", WeatherFormatter.temp(5.4));
        assertEquals("-4 °C", WeatherFormatter.temp(-3.6));
        assertEquals("0 °C", WeatherFormatter.temp(-0.3));
    }

    @Test
    void windDirection_mapsDegreesToCompassPoints() {
        assertEquals("С", WeatherFormatter.windDirection(0));
        assertEquals("В", WeatherFormatter.windDirection(90));
        assertEquals("Ю", WeatherFormatter.windDirection(180));
        assertEquals("ЮЗ", WeatherFormatter.windDirection(225));
        assertEquals("С", WeatherFormatter.windDirection(350));
        assertEquals("С", WeatherFormatter.windDirection(360));
        assertEquals("СЗ", WeatherFormatter.windDirection(-45));
    }

    @Test
    void wind_combinesSpeedAndDirection() {
        assertEquals("3,2 м/с, В", WeatherFormatter.wind(3.24, 90));
    }

    @Test
    void precipitation_zeroMeansNone() {
        assertEquals("нет", WeatherFormatter.precipitation(0));
        assertEquals("1,2 мм", WeatherFormatter.precipitation(1.2));
    }

    @Test
    void pressure_showsHpaAndMmHg() {
        assertEquals("1000 гПа (750 мм рт. ст.)", WeatherFormatter.pressure(1000));
    }

    @Test
    void percent_rounds() {
        assertEquals("45 %", WeatherFormatter.percent(45.4));
    }

    @Test
    void capitalize_handlesEmptyAndNull() {
        assertEquals("Ясно", WeatherFormatter.capitalize("ясно"));
        assertEquals("", WeatherFormatter.capitalize(null));
        assertEquals("", WeatherFormatter.capitalize(" "));
    }
}