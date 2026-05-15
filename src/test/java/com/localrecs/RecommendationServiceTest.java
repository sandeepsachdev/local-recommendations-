package com.localrecs;

import com.localrecs.model.Location;
import com.localrecs.model.SearchResponse;
import com.localrecs.service.GeocodingService;
import com.localrecs.service.RecommendationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class RecommendationServiceTest {

    @Autowired
    RecommendationService service;

    @Autowired
    GeocodingService geocoding;

    @Test
    void geocodesSydneySuburbs() {
        Optional<Location> bondi = geocoding.geocode("Bondi");
        assertThat(bondi).isPresent();
        assertThat(bondi.get().displayName()).contains("2026");

        Optional<Location> manly = geocoding.geocode("Manly");
        assertThat(manly).isPresent();
        assertThat(manly.get().displayName()).contains("2095");
    }

    @Test
    void suburbListIsAlphabetical() {
        List<Location> suburbs = geocoding.allSuburbs();
        assertThat(suburbs).isNotEmpty();
        for (int i = 1; i < suburbs.size(); i++) {
            assertThat(suburbs.get(i).displayName().toLowerCase())
                    .isGreaterThanOrEqualTo(suburbs.get(i - 1).displayName().toLowerCase());
        }
    }

    @Test
    void missingApiKeyReturnsError() {
        SearchResponse r = service.recommend("Bondi", "coffee_shop", 5, null, "rating");
        assertThat(r.error()).contains("GOOGLE_PLACES_API_KEY");
    }

    @Test
    void unknownSuburbReturnsError() {
        SearchResponse r = service.recommend("Atlantis", "coffee_shop", 5, null, "rating");
        assertThat(r.error()).isNotNull();
    }

    @Test
    void unknownCategoryReturnsError() {
        SearchResponse r = service.recommend("Bondi", "barber_shop", 5, null, "rating");
        assertThat(r.error()).isNotNull();
    }
}
