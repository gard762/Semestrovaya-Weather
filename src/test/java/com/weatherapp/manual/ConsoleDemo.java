package com.weatherapp.manual;

import com.weatherapp.AppContext;
import com.weatherapp.model.City;
import com.weatherapp.model.WeatherReport;

public class ConsoleDemo {

    public static void main(String[] args) {
        AppContext ctx = AppContext.create();

        System.out.println("Подсказки для 'Mosc':");
        ctx.cityService().suggest("Mosc").forEach(c -> System.out.println("  " + c.displayName()));

        City city = ctx.cityService().findFirst("Moscow");
        ctx.cityService().select(city);
        System.out.println("Последний город в БД: " + ctx.cityService().getLastCity());

        WeatherReport report = ctx.weatherService().getReport(city);
        System.out.println(report.current());
        System.out.printf("Сегодня: %.1f … %.1f%n", report.todayMin(), report.todayMax());
        report.nextDays().forEach(System.out::println);
    }
}