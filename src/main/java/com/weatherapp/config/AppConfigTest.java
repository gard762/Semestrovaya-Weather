package main.java.com.weatherapp.config;

import main.java.com.weatherapp.exception.ConfigException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppConfigTest {

    @Test
    void parseEnv_skipsCommentsAndBlankLines_andUnquotes() {
        Map<String, String> result = AppConfig.parseEnv(List.of(
                "# comment",
                "",
                "OWM_API_KEY=abc=123",
                "DB_USER = \"sa\"",
                "broken line"));

        assertEquals("abc=123", result.get("OWM_API_KEY"));
        assertEquals("sa", result.get("DB_USER"));
        assertEquals(2, result.size());
    }

    @Test
    void require_missingKey_throwsConfigException() {
        AppConfig config = AppConfig.of(Map.of());
        assertThrows(ConfigException.class, () -> config.require("owm.api-key"));
    }

    @Test
    void require_blankKey_throwsConfigException() {
        AppConfig config = AppConfig.of(Map.of("OWM_API_KEY", "  "));
        assertThrows(ConfigException.class, () -> config.require("owm.api-key"));
    }

    @Test
    void dottedAndEnvStyleKeysAreEquivalent() {
        AppConfig config = AppConfig.of(Map.of("OWM_API_KEY", "secret"));
        assertEquals("secret", config.require("owm.api-key"));
    }

    @Test
    void getInt_usesDefaultAndThrowsOnGarbage() {
        AppConfig config = AppConfig.of(Map.of("owm.timeout-seconds", "abc"));
        assertEquals(5, config.getInt("missing.key", 5));
        assertThrows(ConfigException.class, () -> config.getInt("owm.timeout-seconds", 10));
    }
}