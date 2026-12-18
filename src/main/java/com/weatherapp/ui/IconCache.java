package com.weatherapp.ui;

import javafx.scene.image.Image;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class IconCache {

    private static final Logger log = LoggerFactory.getLogger(IconCache.class);
    private static final String URL_TEMPLATE = "https://openweathermap.org/img/wn/%s@2x.png";

    private final Map<String, Image> cache = new HashMap<>();

    public Image get(String iconCode) {
        if (iconCode == null || iconCode.isBlank()) {
            return null;
        }
        return cache.computeIfAbsent(iconCode, this::load);
    }

    private Image load(String iconCode) {
        String url = String.format(URL_TEMPLATE, iconCode);
        Image image = new Image(url, true);   // true = загрузка в фоне
        image.errorProperty().addListener((obs, was, failed) -> {
            if (failed) {
                log.error("Не удалось загрузить иконку {}", url, image.getException());
                cache.remove(iconCode);       // при следующем показе попробуем снова
            }
        });
        return image;
    }
}