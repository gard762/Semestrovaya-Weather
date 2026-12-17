package main.java.com.weatherapp.config;

import main.java.com.weatherapp.exception.ConfigException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

public final class AppConfig {

    private static final String PROPERTIES_RESOURCE = "/application.properties";
    private static final Path ENV_FILE = Path.of(".env");

    private final Map<String, String> values;

    private AppConfig(Map<String, String> values) {
        this.values = values;
    }

    public static AppConfig load() {
        Map<String, String> merged = new HashMap<>();
        putNormalized(merged, loadProperties());
        putNormalized(merged, loadEnvFile(ENV_FILE));
        putNormalized(merged, System.getenv());
        return new AppConfig(merged);
    }

    public static AppConfig of(Map<String, String> raw) {
        Map<String, String> merged = new HashMap<>();
        putNormalized(merged, raw);
        return new AppConfig(merged);
    }

    public String require(String key) {
        String value = values.get(normalize(key));
        if (value == null || value.isBlank()) {
            throw new ConfigException("Не задан параметр '" + key
                    + "'. Создайте файл .env по образцу .env.example");
        }
        return value;
    }

    public String get(String key, String defaultValue) {
        String value = values.get(normalize(key));
        return value == null ? defaultValue : value;
    }

    public int getInt(String key, int defaultValue) {
        String value = values.get(normalize(key));
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new ConfigException("Параметр '" + key + "' должен быть числом: " + value, e);
        }
    }

    static Map<String, String> parseEnv(List<String> lines) {
        Map<String, String> result = new LinkedHashMap<>();
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            int eq = line.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = line.substring(0, eq).trim();
            String value = unquote(line.substring(eq + 1).trim());
            result.put(key, value);
        }
        return result;
    }

    private static String unquote(String value) {
        if (value.length() >= 2
                && ((value.startsWith("\"") && value.endsWith("\""))
                || (value.startsWith("'") && value.endsWith("'")))) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }

    private static Map<String, String> loadEnvFile(Path path) {
        if (!Files.exists(path)) {
            return Map.of();
        }
        try {
            return parseEnv(Files.readAllLines(path, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new ConfigException("Не удалось прочитать файл " + path, e);
        }
    }

    private static Map<String, String> loadProperties() {
        try (InputStream in = AppConfig.class.getResourceAsStream(PROPERTIES_RESOURCE)) {
            if (in == null) {
                return Map.of();
            }
            Properties props = new Properties();
            props.load(in);
            Map<String, String> result = new HashMap<>();
            for (String name : props.stringPropertyNames()) {
                result.put(name, props.getProperty(name));
            }
            return result;
        } catch (IOException e) {
            throw new ConfigException("Не удалось прочитать application.properties", e);
        }
    }

    private static void putNormalized(Map<String, String> target, Map<String, String> source) {
        source.forEach((k, v) -> target.put(normalize(k), v));
    }

    private static String normalize(String key) {
        return key.trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "_");
    }
}