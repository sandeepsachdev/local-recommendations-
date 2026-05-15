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

    public RecommendationService(GeocodingService geocoding,
                                 GooglePlacesProvider googleProvider) {
        this.geocoding = geocoding;
        this.googleProvider = googleProvider;
    }

    public SearchResponse recommend(String suburb,
                                    String categorySlug,
                                    double radiusKm,
                                    Double minRating,
                                    String sort) {
        if (!googleProvider.isEnabled()) {
            return SearchResponse.error(
                    "Google Places API key is not configured. Set the GOOGLE_PLACES_API_KEY " +
                            "environment variable and restart the app.");
        }

        Optional<ServiceCategory> categoryOpt = ServiceCategory.fromSlug(categorySlug);
        if (categoryOpt.isEmpty()) {
            return SearchResponse.error("Unknown category: " + categorySlug);
        }
        ServiceCategory category = categoryOpt.get();

        Optional<Location> geo = geocoding.geocode(suburb);
        if (geo.isEmpty()) {
            return SearchResponse.error("Please pick a Sydney suburb from the list.");
        }
        Location centre = geo.get();

        List<Place> places = googleProvider.findPlaces(centre, category, radiusKm);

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

        return SearchResponse.success(centre, filtered, "google");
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

    public List<Location> suburbs() {
        return geocoding.allSuburbs();
    }

    public boolean isUsingLiveData() {
        return googleProvider.isEnabled();
    }
}
