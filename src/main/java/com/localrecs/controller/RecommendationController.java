package com.localrecs.controller;

import com.localrecs.model.SearchResponse;
import com.localrecs.model.ServiceCategory;
import com.localrecs.service.RecommendationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class RecommendationController {

    private final RecommendationService service;

    public RecommendationController(RecommendationService service) {
        this.service = service;
    }

    @GetMapping("/categories")
    public List<Map<String, String>> categories() {
        return Arrays.stream(ServiceCategory.values())
                .map(c -> Map.of(
                        "slug", c.getSlug(),
                        "label", c.getLabel(),
                        "icon", c.getIcon()))
                .toList();
    }

    @GetMapping("/recommendations")
    public SearchResponse recommendations(
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lon,
            @RequestParam(defaultValue = "coffee_shop") String category,
            @RequestParam(defaultValue = "5") double radiusKm,
            @RequestParam(required = false) Double minRating,
            @RequestParam(defaultValue = "rating") String sort
    ) {
        return service.recommend(location, lat, lon, category, radiusKm, minRating, sort);
    }
}
