package com.weatherapp.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class WeatherFormatter {

    private static final Locale RU = Locale.forLanguageTag("ru-RU");
    private static final String[] DIRECTIONS = {"С", "СВ", "В", "ЮВ", "Ю", "ЮЗ", "З", "СЗ"};
    private static final double HPA_TO_MMHG = 0.750062;
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("EEE, d MMM", RU);

    private WeatherFormatter() {
    }

    public static String temp(double celsius) {
        long rounded = Math.round(celsius);
        if (rounded == 0) {
            return "0 °C";
        }
        return (rounded > 0 ? "+" : "") + rounded + " °C";
    }

    public static String windDirection(int degrees) {
        int normalized = ((degrees % 360) + 360) % 360;
        return DIRECTIONS[(int) Math.round(normalized / 45.0) % 8];
    }

    public static String wind(double speedMs, int degrees) {
        return String.format(RU, "%.1f м/с, %s", speedMs, windDirection(degrees));
    }

    public static String percent(double value) {
        return Math.round(value) + " %";
    }

    public static String pressure(double hPa) {
        return String.format(RU, "%.0f гПа (%.0f мм рт. ст.)", hPa, hPa * HPA_TO_MMHG);
    }

    public static String precipitation(double mm) {
        return mm < 0.05 ? "нет" : String.format(RU, "%.1f мм", mm);
    }

    public static String dayTitle(LocalDate date) {
        return capitalize(DAY_FORMAT.format(date));
    }

    public static String capitalize(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        return text.substring(0, 1).toUpperCase(RU) + text.substring(1);
    }
}