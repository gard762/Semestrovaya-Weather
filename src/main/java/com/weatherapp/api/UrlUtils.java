package com.weatherapp.api;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;

public final class UrlUtils {

    private static final Pattern API_KEY_PARAM = Pattern.compile("(appid=)[^&]*");

    private UrlUtils() {
    }

    public static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    public static String maskApiKey(String url) {
        return API_KEY_PARAM.matcher(url).replaceAll("$1***");
    }

    public static String coordinate(double value) {
        return String.format(Locale.ROOT, "%.6f", value);
    }
}