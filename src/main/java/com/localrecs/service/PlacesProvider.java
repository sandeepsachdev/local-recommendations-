package com.localrecs.service;

import com.localrecs.model.Location;
import com.localrecs.model.Place;
import com.localrecs.model.ServiceCategory;

import java.util.List;

public interface PlacesProvider {
    String name();

    List<Place> findPlaces(Location centre, ServiceCategory category, double radiusKm);
}
