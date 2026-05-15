package com.localrecs.service;

import com.localrecs.model.Location;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
public class GeocodingService {

    private final Map<String, Location> postcodeIndex = new HashMap<>();
    private final Map<String, Location> suburbIndex = new HashMap<>();

    @Value("${app.default-location:Sydney}")
    private String defaultLocation;

    public GeocodingService() {
        seed();
    }

    private void add(String postcode, String suburb, String state, double lat, double lon) {
        String display = suburb + ", " + state + " " + postcode;
        Location loc = new Location(lat, lon, display);
        postcodeIndex.putIfAbsent(postcode, loc);
        suburbIndex.put(normalise(suburb + " " + state), loc);
        suburbIndex.put(normalise(suburb), loc);
    }

    private void seed() {
        // NSW
        add("2000", "Sydney", "NSW", -33.8688, 151.2093);
        add("2010", "Surry Hills", "NSW", -33.8847, 151.2106);
        add("2011", "Potts Point", "NSW", -33.8714, 151.2247);
        add("2026", "Bondi", "NSW", -33.8915, 151.2767);
        add("2031", "Randwick", "NSW", -33.9173, 151.2413);
        add("2037", "Glebe", "NSW", -33.8806, 151.1859);
        add("2040", "Leichhardt", "NSW", -33.8830, 151.1556);
        add("2042", "Newtown", "NSW", -33.8978, 151.1794);
        add("2060", "North Sydney", "NSW", -33.8389, 151.2073);
        add("2065", "Crows Nest", "NSW", -33.8266, 151.1990);
        add("2088", "Mosman", "NSW", -33.8281, 151.2436);
        add("2095", "Manly", "NSW", -33.7969, 151.2855);
        add("2150", "Parramatta", "NSW", -33.8150, 151.0011);
        add("2170", "Liverpool", "NSW", -33.9209, 150.9237);
        add("2300", "Newcastle", "NSW", -32.9283, 151.7817);
        add("2500", "Wollongong", "NSW", -34.4278, 150.8931);

        // VIC
        add("3000", "Melbourne", "VIC", -37.8136, 144.9631);
        add("3065", "Fitzroy", "VIC", -37.7984, 144.9786);
        add("3066", "Collingwood", "VIC", -37.8019, 144.9881);
        add("3121", "Richmond", "VIC", -37.8197, 144.9986);
        add("3141", "South Yarra", "VIC", -37.8389, 144.9908);
        add("3182", "St Kilda", "VIC", -37.8676, 144.9810);
        add("3206", "Albert Park", "VIC", -37.8403, 144.9526);
        add("3220", "Geelong", "VIC", -38.1499, 144.3617);

        // QLD
        add("4000", "Brisbane", "QLD", -27.4698, 153.0251);
        add("4006", "Fortitude Valley", "QLD", -27.4566, 153.0351);
        add("4101", "South Brisbane", "QLD", -27.4810, 153.0234);
        add("4217", "Surfers Paradise", "QLD", -28.0023, 153.4145);
        add("4870", "Cairns", "QLD", -16.9186, 145.7781);

        // WA
        add("6000", "Perth", "WA", -31.9523, 115.8613);
        add("6008", "Subiaco", "WA", -31.9489, 115.8267);
        add("6011", "Cottesloe", "WA", -32.0001, 115.7569);
        add("6160", "Fremantle", "WA", -32.0569, 115.7439);

        // SA
        add("5000", "Adelaide", "SA", -34.9285, 138.6007);
        add("5006", "North Adelaide", "SA", -34.9059, 138.5946);
        add("5067", "Norwood", "SA", -34.9216, 138.6320);

        // ACT
        add("2600", "Canberra", "ACT", -35.2809, 149.1300);
        add("2612", "Braddon", "ACT", -35.2700, 149.1340);

        // TAS
        add("7000", "Hobart", "TAS", -42.8821, 147.3272);
        add("7250", "Launceston", "TAS", -41.4332, 147.1441);

        // NT
        add("0800", "Darwin", "NT", -12.4634, 130.8456);
    }

    private String normalise(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    public Optional<Location> geocode(String query) {
        if (query == null || query.isBlank()) {
            return Optional.empty();
        }
        String trimmed = query.trim();

        if (trimmed.matches("\\d{3,4}")) {
            String padded = trimmed.length() == 3 ? "0" + trimmed : trimmed;
            return Optional.ofNullable(postcodeIndex.get(padded));
        }

        String norm = normalise(trimmed);
        Location exact = suburbIndex.get(norm);
        if (exact != null) {
            return Optional.of(exact);
        }

        return suburbIndex.entrySet().stream()
                .filter(e -> e.getKey().contains(norm) || norm.contains(e.getKey()))
                .map(Map.Entry::getValue)
                .findFirst();
    }

    public Location getDefaultLocation() {
        return geocode(defaultLocation).orElse(postcodeIndex.get("2000"));
    }
}
