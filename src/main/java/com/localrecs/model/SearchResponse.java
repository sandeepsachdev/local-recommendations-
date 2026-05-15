package com.localrecs.model;

import java.util.List;

public record SearchResponse(
        Location location,
        List<Place> places,
        String dataSource,
        String error
) {
    public static SearchResponse success(Location location, List<Place> places, String dataSource) {
        return new SearchResponse(location, places, dataSource, null);
    }

    public static SearchResponse error(String message) {
        return new SearchResponse(null, List.of(), null, message);
    }
}
