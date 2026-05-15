package com.localrecs.service;

import com.localrecs.model.Location;
import com.localrecs.model.Place;
import com.localrecs.model.SearchResponse;
import com.localrecs.model.ServiceCategory;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final GeocodingService geocoding;
    private final GooglePlacesProvider googleProvider;
    private final MockPlacesProvider mockProvider;

    public RecommendationService(GeocodingService geocoding,
                                 GooglePlacesProvider googleProvider,
                                 MockPlacesProvider mockProvider) {
        this.geocoding = geocoding;
        this.googleProvider = googleProvider;
        this.mockProvider = mockProvider;
    }

    public SearchResponse recommend(String locationQuery,
                                    Double lat, Double lon,
                                    String categorySlug,
                                    double radiusKm,
                                    Double minRating,
                                    String sort) {
        Optional<ServiceCategory> categoryOpt = ServiceCategory.fromSlug(categorySlug);
        if (categoryOpt.isEmpty()) {
            return SearchResponse.error("Unknown category: " + categorySlug);
        }
        ServiceCategory category = categoryOpt.get();

        Location centre;
        if (lat != null && lon != null) {
            centre = new Location(lat, lon, "Current location");
        } else {
            Optional<Location> geo = geocoding.geocode(locationQuery);
            if (geo.isEmpty()) {
                return SearchResponse.error(
                        "Could not find location \"" + locationQuery + "\". " +
                                "Try a major Australian suburb name or 4-digit postcode.");
            }
            centre = geo.get();
        }

        PlacesProvider provider = googleProvider.isEnabled() ? googleProvider : mockProvider;
        List<Place> places = provider.findPlaces(centre, category, radiusKm);

        if (places.isEmpty() && provider != mockProvider) {
            places = mockProvider.findPlaces(centre, category, radiusKm);
            provider = mockProvider;
        }

        for (Place p : places) {
            if (p.getDistanceKm() == 0 && (p.getLatitude() != 0 || p.getLongitude() != 0)) {
                p.setDistanceKm(Math.round(Location.distanceKm(
                        centre.latitude(), centre.longitude(),
                        p.getLatitude(), p.getLongitude()) * 10) / 10.0);
            }
        }

        List<Place> filtered = places.stream()
                .filter(p -> p.getDistanceKm() <= radiusKm)
                .filter(p -> minRating == null || (p.getRating() != null && p.getRating() >= minRating))
                .sorted(sortFor(sort))
                .collect(Collectors.toList());

        return SearchResponse.success(centre, filtered, provider.name());
    }

    private Comparator<Place> sortFor(String sort) {
        if (sort == null) sort = "rating";
        return switch (sort.toLowerCase()) {
            case "distance" -> Comparator.comparingDouble(Place::getDistanceKm);
            case "reviews" -> Comparator.comparingInt((Place p) ->
                    p.getReviewCount() == null ? 0 : p.getReviewCount()).reversed();
            default -> Comparator
                    .comparingDouble((Place p) -> p.getRating() == null ? 0 : p.getRating())
                    .reversed()
                    .thenComparingDouble(Place::getDistanceKm);
        };
    }

    public List<ServiceCategory> categories() {
        return List.of(ServiceCategory.values());
    }

    public boolean isUsingLiveData() {
        return googleProvider.isEnabled();
    }
}
