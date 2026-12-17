package com.weatherapp.api;

@FunctionalInterface
public interface HttpFetcher {

    String get(String url);
}