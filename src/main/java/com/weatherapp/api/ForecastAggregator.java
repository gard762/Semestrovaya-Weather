package com.weatherapp.api;

import com.weatherapp.model.DailyForecast;
import com.weatherapp.model.ForecastEntry;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class ForecastAggregator {

    private static final int NOON_SECONDS = 12 * 3600;

    public List<DailyForecast> aggregate(List<ForecastEntry> entries) {
        Map<LocalDate, List<ForecastEntry>> byDate = entries.stream()
                .collect(Collectors.groupingBy(
                        e -> e.time().toLocalDate(), TreeMap::new, Collectors.toList()));

        List<DailyForecast> result = new ArrayList<>();
        byDate.forEach((date, dayEntries) -> result.add(summarize(date, dayEntries)));
        return result;
    }

    public List<DailyForecast> nextDays(List<DailyForecast> daily, LocalDate today, int count) {
        return daily.stream()
                .filter(d -> d.date().isAfter(today))
                .limit(count)
                .toList();
    }

    private DailyForecast summarize(LocalDate date, List<ForecastEntry> entries) {
        double min = entries.stream().mapToDouble(ForecastEntry::tempMin).min().orElseThrow();
        double max = entries.stream().mapToDouble(ForecastEntry::tempMax).max().orElseThrow();
        double precipitation = entries.stream().mapToDouble(ForecastEntry::precipitationMm).sum();

        ForecastEntry representative = entries.stream()
                .min(Comparator.comparingInt(e ->
                        Math.abs(e.time().toLocalTime().toSecondOfDay() - NOON_SECONDS)))
                .orElseThrow();

        return new DailyForecast(date, min, max, precipitation,
                representative.description(), toDayIcon(representative.iconCode()));
    }

    static String toDayIcon(String icon) {
        if (icon != null && icon.endsWith("n")) {
            return icon.substring(0, icon.length() - 1) + "d";
        }
        return icon;
    }
}