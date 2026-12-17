package com.weatherapp.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class UrlUtilsTest {

    @Test
    void maskApiKey_hidesKeyInMiddleAndAtEnd() {
        assertEquals("http://x/a?appid=***&q=1", UrlUtils.maskApiKey("http://x/a?appid=SECRET&q=1"));
        assertEquals("http://x/a?q=1&appid=***", UrlUtils.maskApiKey("http://x/a?q=1&appid=SECRET"));
    }

    @Test
    void encode_escapesCyrillicAndSpaces() {
        String encoded = UrlUtils.encode("Нижний Новгород");
        assertFalse(encoded.contains(" "));
        assertFalse(encoded.contains("Н"));
    }

    @Test
    void coordinate_usesDotAndFixedDigits() {
        assertEquals("-0.127600", UrlUtils.coordinate(-0.1276));
    }
}