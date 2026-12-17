package main.java.com.weatherapp.model;

public record City(Long id, String name, String country, String state, double lat, double lon) {

    public String displayName() {
        StringBuilder sb = new StringBuilder(name);
        if (state != null && !state.isBlank()) {
            sb.append(", ").append(state);
        }
        sb.append(", ").append(country);
        return sb.toString();
    }
}