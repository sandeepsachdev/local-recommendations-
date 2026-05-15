package com.localrecs.model;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public enum ServiceCategory {
    DOCTOR("doctor", "Doctors", "doctor", List.of("doctor")),
    PHYSIOTHERAPIST("physiotherapist", "Physiotherapists", "physiotherapist", List.of("physiotherapist")),
    DENTIST("dentist", "Dentists", "dentist", List.of("dentist")),
    HAIRDRESSER("hairdresser", "Hairdressers", "hair_care", List.of("hair_care", "beauty_salon")),
    BAKERY("bakery", "Bakeries", "bakery", List.of("bakery")),
    GROCERY("grocery", "Groceries", "supermarket", List.of("supermarket", "grocery_or_supermarket")),
    CAR_SERVICE("car_service", "Car Service", "car_repair", List.of("car_repair")),
    CHEMIST("chemist", "Chemists", "pharmacy", List.of("pharmacy")),
    COFFEE_SHOP("coffee_shop", "Coffee Shops", "cafe", List.of("cafe")),
    FLORIST("florist", "Florists", "florist", List.of("florist"));

    private final String slug;
    private final String label;
    private final String icon;
    private final List<String> googleTypes;

    ServiceCategory(String slug, String label, String icon, List<String> googleTypes) {
        this.slug = slug;
        this.label = label;
        this.icon = icon;
        this.googleTypes = googleTypes;
    }

    public String getSlug() {
        return slug;
    }

    public String getLabel() {
        return label;
    }

    public String getIcon() {
        return icon;
    }

    public List<String> getGoogleTypes() {
        return googleTypes;
    }

    public static Optional<ServiceCategory> fromSlug(String slug) {
        if (slug == null) {
            return Optional.empty();
        }
        return Arrays.stream(values())
                .filter(c -> c.slug.equalsIgnoreCase(slug))
                .findFirst();
    }
}
