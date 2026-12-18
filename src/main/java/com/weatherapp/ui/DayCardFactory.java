package com.weatherapp.ui;

import com.weatherapp.model.DailyForecast;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public final class DayCardFactory {

    private DayCardFactory() {
    }

    public static VBox create(DailyForecast day, IconCache icons) {
        Label title = new Label(WeatherFormatter.dayTitle(day.date()));
        title.getStyleClass().add("day-title");

        ImageView icon = new ImageView();
        icon.setImage(icons.get(day.iconCode()));
        icon.setFitWidth(64);
        icon.setFitHeight(64);
        icon.setPreserveRatio(true);

        Label range = new Label(WeatherFormatter.temp(day.tempMin()) + " … " + WeatherFormatter.temp(day.tempMax()));
        range.getStyleClass().add("day-range");

        Label description = new Label(WeatherFormatter.capitalize(day.description()));
        description.setWrapText(true);
        description.setAlignment(Pos.CENTER);

        Label precipitation = new Label("Осадки: " + WeatherFormatter.precipitation(day.precipitationMm()));
        precipitation.getStyleClass().add("caption");

        VBox card = new VBox(6, title, icon, range, description, precipitation);
        card.setAlignment(Pos.TOP_CENTER);
        card.getStyleClass().addAll("card", "day-card");
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);   // 4 карточки делят ширину поровну
        return card;
    }
}