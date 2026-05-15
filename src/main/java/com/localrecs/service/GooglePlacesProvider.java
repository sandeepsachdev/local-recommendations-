package com.localrecs.service;

import com.localrecs.model.Location;
import com.localrecs.model.Place;
import com.localrecs.model.ServiceCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class GooglePlacesProvider implements PlacesProvider {

    private static final Logger log = LoggerFactory.getLogger(GooglePlacesProvider.class);
    private static final String NEARBY_URL = "https://places.googleapis.com/v1/places:searchNearby";

    private final String apiKey;
    private final WebClient webClient;

    public GooglePlacesProvider(@Value("${app.google-places-api-key:}") String apiKey) {
        this.apiKey = apiKey;
        this.webClient = WebClient.builder().build();
    }

    @Override
    public String name() {
        return "google";
    }

    public boolean isEnabled() {
        return apiKey != null && !apiKey.isBlank();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Place> findPlaces(Location centre, ServiceCategory category, double radiusKm) {
        if (!isEnabled()) {
            return List.of();
        }

        Map<String, Object> body = Map.of(
                "includedTypes", category.getGoogleTypes(),
                "maxResultCount", 20,
                "locationRestriction", Map.of(
                        "circle", Map.of(
                                "center", Map.of(
                                        "latitude", centre.latitude(),
                                        "longitude", centre.longitude()
                                ),
                                "radius", Math.min(radiusKm * 1000, 50000)
                        )
                )
        );

        String fieldMask = String.join(",",
                "places.id",
                "places.displayName",
                "places.formattedAddress",
                "places.location",
                "places.rating",
                "places.userRatingCount",
                "places.priceLevel",
                "places.regularOpeningHours",
                "places.currentOpeningHours.openNow",
                "places.nationalPhoneNumber",
                "places.websiteUri",
                "places.photos");

        try {
            Map<String, Object> response = webClient.post()
                    .uri(NEARBY_URL)
                    .header("X-Goog-Api-Key", apiKey)
                    .header("X-Goog-FieldMask", fieldMask)
                    .header("Content-Type", "application/json")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .timeout(Duration.ofSeconds(8))
                    .block();

            if (response == null || !response.containsKey("places")) {
                return List.of();
            }

            List<Map<String, Object>> rawPlaces = (List<Map<String, Object>>) response.get("places");
            List<Place> places = new ArrayList<>();
            for (Map<String, Object> raw : rawPlaces) {
                places.add(toPlace(raw, category, centre));
            }
            return places;
        } catch (Exception e) {
            log.warn("Google Places lookup failed: {}", e.getMessage());
            return List.of();
        }
    }

    @SuppressWarnings("unchecked")
    private Place toPlace(Map<String, Object> raw, ServiceCategory category, Location centre) {
        Place p = new Place();
        p.setId((String) raw.get("id"));
        Map<String, Object> displayName = (Map<String, Object>) raw.get("displayName");
        p.setName(displayName != null ? (String) displayName.get("text") : "Unknown");
        p.setCategory(category.getSlug());
        p.setCategoryLabel(category.getLabel());
        p.setAddress((String) raw.get("formattedAddress"));

        Map<String, Object> location = (Map<String, Object>) raw.get("location");
        if (location != null) {
            p.setLatitude(((Number) location.get("latitude")).doubleValue());
            p.setLongitude(((Number) location.get("longitude")).doubleValue());
            p.setDistanceKm(Math.round(
                    Location.distanceKm(centre.latitude(), centre.longitude(),
                            p.getLatitude(), p.getLongitude()) * 10) / 10.0);
        }

        if (raw.get("rating") != null) {
            p.setRating(((Number) raw.get("rating")).doubleValue());
        }
        if (raw.get("userRatingCount") != null) {
            p.setReviewCount(((Number) raw.get("userRatingCount")).intValue());
        }
        if (raw.get("priceLevel") instanceof String pl) {
            p.setPriceLevel(translatePriceLevel(pl));
        }
        p.setPhone((String) raw.get("nationalPhoneNumber"));
        p.setWebsite((String) raw.get("websiteUri"));

        List<Map<String, Object>> photos = (List<Map<String, Object>>) raw.get("photos");
        if (photos != null && !photos.isEmpty()) {
            String photoName = (String) photos.get(0).get("name");
            p.setPhotoUrl("https://places.googleapis.com/v1/" + photoName
                    + "/media?maxWidthPx=640&key=" + apiKey);
        }

        Map<String, Object> hours = (Map<String, Object>) raw.get("regularOpeningHours");
        if (hours != null && hours.get("weekdayDescriptions") instanceof List<?> desc) {
            p.setOpeningHours((List<String>) desc);
        }
        Map<String, Object> currentHours = (Map<String, Object>) raw.get("currentOpeningHours");
        if (currentHours != null && currentHours.get("openNow") instanceof Boolean b) {
            p.setOpenNow(b);
        }

        return p;
    }

    private String translatePriceLevel(String pl) {
        return switch (pl) {
            case "PRICE_LEVEL_FREE" -> "Free";
            case "PRICE_LEVEL_INEXPENSIVE" -> "$";
            case "PRICE_LEVEL_MODERATE" -> "$$";
            case "PRICE_LEVEL_EXPENSIVE" -> "$$$";
            case "PRICE_LEVEL_VERY_EXPENSIVE" -> "$$$$";
            default -> "";
        };
    }
}
