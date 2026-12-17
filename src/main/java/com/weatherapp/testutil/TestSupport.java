package main.java.com.weatherapp.testutil;

import main.java.com.weatherapp.config.AppConfig;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;

public final class TestSupport {

    private TestSupport() {
    }

    public static String read(String name) {
        try (InputStream in = TestSupport.class.getResourceAsStream("/" + name)) {
            Objects.requireNonNull(in, "Нет тестового файла: " + name);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public static AppConfig config() {
        return AppConfig.of(Map.of(
                "owm.api-key", "test-key",
                "owm.base-url", "http://localhost",
                "owm.units", "metric",
                "owm.lang", "ru"));
    }
}