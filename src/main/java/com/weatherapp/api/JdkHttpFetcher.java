package com.weatherapp.api;

import com.weatherapp.config.AppConfig;
import com.weatherapp.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class JdkHttpFetcher implements com.weatherapp.api.HttpFetcher {

    private static final Logger log = LoggerFactory.getLogger(JdkHttpFetcher.class);

    private final HttpClient client;
    private final Duration timeout;

    public JdkHttpFetcher(AppConfig config) {
        this.timeout = Duration.ofSeconds(config.getInt("owm.timeout-seconds", 10));
        this.client = HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    @Override
    public String get(String url) {
        log.debug("GET {}", UrlUtils.maskApiKey(url));
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(timeout)
                .GET()
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            int code = response.statusCode();
            if (code >= 200 && code < 300) {
                return response.body();
            }
            ApiException error = toException(code);
            log.warn("HTTP {} для {}", code, UrlUtils.maskApiKey(url));
            throw error;
        } catch (IOException e) {
            throw new ApiException("Не удалось связаться с сервером погоды. Проверьте подключение к интернету", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("Запрос был прерван", e);
        }
    }

    private static ApiException toException(int code) {
        return switch (code) {
            case 401 -> new ApiException(
                    "Неверный или ещё не активированный API-ключ (новый ключ может активироваться до 2 часов)", code);
            case 404 -> new ApiException("Ресурс не найден (HTTP 404)", code);
            case 429 -> new ApiException("Превышен лимит запросов к API, попробуйте позже", code);
            default -> new ApiException("Сервер погоды вернул ошибку HTTP " + code, code);
        };
    }
}