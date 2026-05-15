package com.localrecs;

import com.localrecs.model.SearchResponse;
import com.localrecs.service.RecommendationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class RecommendationServiceTest {

    @Autowired
    RecommendationService service;

    @Test
    void findsPlacesByPostcode() {
        SearchResponse r = service.recommend("2010", null, null, "coffee_shop", 5, null, "rating");
        assertThat(r.error()).isNull();
        assertThat(r.location().displayName()).contains("Surry Hills");
        assertThat(r.places()).isNotEmpty();
        assertThat(r.places().get(0).getRating()).isGreaterThanOrEqualTo(3.5);
    }

    @Test
    void findsPlacesBySuburb() {
        SearchResponse r = service.recommend("Bondi", null, null, "bakery", 5, null, "distance");
        assertThat(r.error()).isNull();
        assertThat(r.places()).isNotEmpty();
        for (int i = 1; i < r.places().size(); i++) {
            assertThat(r.places().get(i).getDistanceKm())
                    .isGreaterThanOrEqualTo(r.places().get(i - 1).getDistanceKm());
        }
    }

    @Test
    void filtersByMinRating() {
        SearchResponse r = service.recommend("Melbourne", null, null, "florist", 10, 4.5, "rating");
        assertThat(r.error()).isNull();
        for (var p : r.places()) {
            assertThat(p.getRating()).isGreaterThanOrEqualTo(4.5);
        }
    }

    @Test
    void filtersByRadius() {
        SearchResponse r = service.recommend("Perth", null, null, "chemist", 2, null, "distance");
        assertThat(r.error()).isNull();
        for (var p : r.places()) {
            assertThat(p.getDistanceKm()).isLessThanOrEqualTo(2.0);
        }
    }

    @Test
    void unknownLocationReturnsError() {
        SearchResponse r = service.recommend("Atlantis", null, null, "coffee_shop", 5, null, "rating");
        assertThat(r.error()).isNotNull();
        assertThat(r.places()).isEmpty();
    }

    @Test
    void unknownCategoryReturnsError() {
        SearchResponse r = service.recommend("Sydney", null, null, "barber_shop", 5, null, "rating");
        assertThat(r.error()).isNotNull();
    }

    @Test
    void acceptsCoordinates() {
        SearchResponse r = service.recommend(null, -33.8688, 151.2093, "florist", 3, null, "rating");
        assertThat(r.error()).isNull();
        assertThat(r.places()).isNotEmpty();
    }
}
