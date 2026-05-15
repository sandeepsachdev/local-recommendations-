package com.localrecs.service;

import com.localrecs.model.Location;
import com.localrecs.model.Place;
import com.localrecs.model.ServiceCategory;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

@Component
public class MockPlacesProvider implements PlacesProvider {

    private static final String[] DOCTOR_NAMES = {
            "City Family Medical Centre", "Wellbeing Clinic", "GreenLeaf GP", "Harbourside Medical",
            "Sunrise Health Practice", "Cornerstone Medical", "Riverbank Doctors", "Park View Medical"
    };
    private static final String[] PHYSIO_NAMES = {
            "Move Better Physio", "Active Recovery Physio", "Bayside Sports Physio", "Core Health Physio",
            "Peak Performance Physio", "Backbone Physiotherapy"
    };
    private static final String[] DENTIST_NAMES = {
            "Bright Smile Dental", "Pearl Dental Studio", "Family Dental Care", "Modern Dental Clinic",
            "Sunshine Dental", "Coastal Dental Group"
    };
    private static final String[] HAIRDRESSER_NAMES = {
            "The Cutting Room", "Salon Lumiere", "Tide & Trim", "Mane Street Hair", "Vogue Hair Studio",
            "Stylebox Salon", "The Barber Shop"
    };
    private static final String[] BAKERY_NAMES = {
            "Flour & Stone Bakery", "Sourdough & Co", "The Croissant House", "Daily Bread Bakery",
            "Crust Artisan Bakery", "The Pie Lab"
    };
    private static final String[] GROCERY_NAMES = {
            "Fresh Market Grocer", "Harvest Co-op", "Local Pantry", "The Greengrocer",
            "Cornerstone Supermarket", "Earth & Pantry"
    };
    private static final String[] CAR_SERVICE_NAMES = {
            "Reliable Auto Care", "Pit Stop Mechanics", "AAA Auto Service", "Highway Motors",
            "Suburb Auto Repair", "Express Car Service"
    };
    private static final String[] CHEMIST_NAMES = {
            "Healthwise Pharmacy", "TerryWhite Chemmart", "Priceline Pharmacy", "Community Chemist",
            "Pharmacy 4 Less", "Wellness Pharmacy"
    };
    private static final String[] COFFEE_NAMES = {
            "Single Origin Roasters", "The Daily Grind", "Bean Scene Cafe", "Sunrise Espresso",
            "Brew & Co", "Cafe Industry", "The Coffee Den", "Little Marionette"
    };
    private static final String[] FLORIST_NAMES = {
            "Petal & Stem", "Wildflower Florist", "Bloom & Wild", "The Flower Cart",
            "Posy Florist", "Garden Gate Flowers"
    };

    private static final String[] STREETS = {
            "King St", "Queen St", "George St", "Victoria Rd", "Park Ave", "Bay St",
            "Market St", "High St", "Church St", "Beach Rd", "Station St", "Crown St"
    };

    private static final String[] REVIEW_TEMPLATES = {
            "Absolutely fantastic experience. The staff were welcoming and professional.",
            "Have been coming here for years - never disappointed. Highly recommended.",
            "Great service, fair prices, and a really friendly local feel.",
            "Quality was outstanding. Will definitely return.",
            "Friendly and knowledgeable team. Felt very well looked after.",
            "A real gem in the neighbourhood. Five stars from us.",
            "Quick, easy and the staff went above and beyond.",
            "Beautiful space and excellent service. Worth the visit.",
            "Honestly the best in the area - tell your friends!",
            "Pleasantly surprised by the quality. Will be back soon."
    };

    private static final String[] AUTHORS = {
            "Sarah M.", "James L.", "Priya K.", "Tom W.", "Emma R.", "Daniel S.",
            "Ava H.", "Liam P.", "Olivia B.", "Noah T.", "Mia C.", "Ethan G."
    };

    @Override
    public String name() {
        return "mock";
    }

    @Override
    public List<Place> findPlaces(Location centre, ServiceCategory category, double radiusKm) {
        long seed = ((long) Math.floor(centre.latitude() * 1000)) * 1_000_000L
                + (long) Math.floor(centre.longitude() * 1000) * 100L
                + category.ordinal();
        Random rng = new Random(seed);

        String[] names = namesFor(category);
        int count = 6 + rng.nextInt(5);
        List<Place> places = new ArrayList<>();

        String suburb = extractSuburb(centre.displayName());
        String state = extractState(centre.displayName());
        String postcode = extractPostcode(centre.displayName());
        boolean genericLocation = "Current location".equalsIgnoreCase(centre.displayName());

        for (int i = 0; i < count; i++) {
            String baseName = names[rng.nextInt(names.length)];
            String name = genericLocation ? baseName : (baseName + " " + suburb);

            double bearing = rng.nextDouble() * 2 * Math.PI;
            double distance = (0.2 + rng.nextDouble() * Math.min(radiusKm, 8.0));
            double[] coords = offset(centre.latitude(), centre.longitude(), bearing, distance);

            Place place = new Place();
            place.setId(category.getSlug() + "-" + i + "-" + Math.abs((name + centre.displayName()).hashCode()));
            place.setName(name);
            place.setCategory(category.getSlug());
            place.setCategoryLabel(category.getLabel());
            place.setLatitude(coords[0]);
            place.setLongitude(coords[1]);

            int streetNum = 10 + rng.nextInt(380);
            String street = STREETS[rng.nextInt(STREETS.length)];
            place.setAddress(genericLocation
                    ? streetNum + " " + street
                    : streetNum + " " + street + ", " + suburb);
            place.setSuburb(genericLocation ? "" : suburb);
            place.setState(genericLocation ? "" : state);
            place.setPostcode(genericLocation ? "" : postcode);

            double rating = Math.round((3.5 + rng.nextDouble() * 1.5) * 10) / 10.0;
            place.setRating(rating);
            place.setReviewCount(15 + rng.nextInt(620));
            place.setPriceLevel(priceLevelFor(category, rng));
            place.setPhone(generatePhone(rng));
            place.setWebsite("https://example.com/" + slug(name));
            place.setPhotoUrl(photoUrlFor(category, i));

            place.setOpeningHours(generateHours(category, rng));
            place.setOpenNow(isOpenNow(place.getOpeningHours()));
            place.setDistanceKm(Math.round(distance * 10) / 10.0);

            place.setTopReviews(generateReviews(rng, rating));
            places.add(place);
        }

        places.sort((a, b) -> {
            int byRating = Double.compare(b.getRating(), a.getRating());
            if (byRating != 0) return byRating;
            return Double.compare(a.getDistanceKm(), b.getDistanceKm());
        });

        return places;
    }

    private String[] namesFor(ServiceCategory category) {
        return switch (category) {
            case DOCTOR -> DOCTOR_NAMES;
            case PHYSIOTHERAPIST -> PHYSIO_NAMES;
            case DENTIST -> DENTIST_NAMES;
            case HAIRDRESSER -> HAIRDRESSER_NAMES;
            case BAKERY -> BAKERY_NAMES;
            case GROCERY -> GROCERY_NAMES;
            case CAR_SERVICE -> CAR_SERVICE_NAMES;
            case CHEMIST -> CHEMIST_NAMES;
            case COFFEE_SHOP -> COFFEE_NAMES;
            case FLORIST -> FLORIST_NAMES;
        };
    }

    private String photoUrlFor(ServiceCategory category, int idx) {
        // Picsum returns curated stock photos, seeded for stable images per place.
        String seed = category.getSlug() + "-" + idx;
        return "https://picsum.photos/seed/" + seed + "/640/400";
    }

    private double[] offset(double lat, double lon, double bearing, double distanceKm) {
        double earthRadius = 6371.0;
        double angularDistance = distanceKm / earthRadius;
        double latRad = Math.toRadians(lat);
        double lonRad = Math.toRadians(lon);

        double newLat = Math.asin(Math.sin(latRad) * Math.cos(angularDistance)
                + Math.cos(latRad) * Math.sin(angularDistance) * Math.cos(bearing));
        double newLon = lonRad + Math.atan2(
                Math.sin(bearing) * Math.sin(angularDistance) * Math.cos(latRad),
                Math.cos(angularDistance) - Math.sin(latRad) * Math.sin(newLat));

        return new double[]{Math.toDegrees(newLat), Math.toDegrees(newLon)};
    }

    private String priceLevelFor(ServiceCategory category, Random rng) {
        return switch (category) {
            case COFFEE_SHOP, BAKERY, FLORIST -> "$".repeat(1 + rng.nextInt(2));
            case GROCERY, CHEMIST -> "$";
            case DOCTOR, DENTIST, PHYSIOTHERAPIST -> "$".repeat(2 + rng.nextInt(2));
            case CAR_SERVICE -> "$".repeat(1 + rng.nextInt(3));
            case HAIRDRESSER -> "$".repeat(1 + rng.nextInt(3));
        };
    }

    private String generatePhone(Random rng) {
        return String.format("(0%d) %04d %04d", 2 + rng.nextInt(7), rng.nextInt(10000), rng.nextInt(10000));
    }

    private List<String> generateHours(ServiceCategory category, Random rng) {
        boolean openWeekends = switch (category) {
            case COFFEE_SHOP, BAKERY, GROCERY, CHEMIST, HAIRDRESSER, FLORIST -> true;
            case DOCTOR, DENTIST, PHYSIOTHERAPIST -> rng.nextBoolean();
            case CAR_SERVICE -> rng.nextDouble() < 0.5;
        };

        int openHour = switch (category) {
            case BAKERY, COFFEE_SHOP -> 6 + rng.nextInt(2);
            case GROCERY, CHEMIST -> 7 + rng.nextInt(2);
            default -> 8 + rng.nextInt(2);
        };
        int closeHour = switch (category) {
            case BAKERY, COFFEE_SHOP -> 15 + rng.nextInt(3);
            case DOCTOR, DENTIST, PHYSIOTHERAPIST -> 17 + rng.nextInt(2);
            case GROCERY, CHEMIST -> 19 + rng.nextInt(3);
            default -> 17 + rng.nextInt(3);
        };

        List<String> hours = new ArrayList<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            boolean weekend = day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
            if (weekend && !openWeekends) {
                hours.add(dayLabel(day) + ": Closed");
            } else {
                int oh = openHour + (weekend ? 1 : 0);
                int ch = closeHour - (day == DayOfWeek.SUNDAY ? 2 : 0);
                hours.add(String.format("%s: %s – %s",
                        dayLabel(day),
                        LocalTime.of(oh, 0).toString(),
                        LocalTime.of(ch, 0).toString()));
            }
        }
        return hours;
    }

    private String dayLabel(DayOfWeek day) {
        String full = day.toString();
        return full.charAt(0) + full.substring(1).toLowerCase(Locale.ROOT);
    }

    private boolean isOpenNow(List<String> hours) {
        DayOfWeek today = LocalTime.now().isAfter(LocalTime.MIDNIGHT)
                ? java.time.LocalDate.now().getDayOfWeek()
                : java.time.LocalDate.now().getDayOfWeek();
        String prefix = dayLabel(today) + ":";
        for (String line : hours) {
            if (line.startsWith(prefix)) {
                if (line.contains("Closed")) return false;
                try {
                    String[] parts = line.substring(prefix.length()).trim().split("–|-");
                    LocalTime open = LocalTime.parse(parts[0].trim());
                    LocalTime close = LocalTime.parse(parts[1].trim());
                    LocalTime now = LocalTime.now();
                    return !now.isBefore(open) && now.isBefore(close);
                } catch (Exception ignored) {
                    return false;
                }
            }
        }
        return false;
    }

    private List<Place.Review> generateReviews(Random rng, double avgRating) {
        int count = 2 + rng.nextInt(2);
        List<Place.Review> reviews = new ArrayList<>();
        String[] times = {"a week ago", "2 weeks ago", "a month ago", "3 months ago", "6 months ago"};
        for (int i = 0; i < count; i++) {
            double r = Math.max(3.0, Math.min(5.0, avgRating + (rng.nextDouble() - 0.5)));
            reviews.add(new Place.Review(
                    AUTHORS[rng.nextInt(AUTHORS.length)],
                    Math.round(r),
                    REVIEW_TEMPLATES[rng.nextInt(REVIEW_TEMPLATES.length)],
                    times[rng.nextInt(times.length)]
            ));
        }
        return reviews;
    }

    private String slug(String name) {
        return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    private String extractSuburb(String displayName) {
        if (displayName == null) return "Local";
        int comma = displayName.indexOf(',');
        return comma > 0 ? displayName.substring(0, comma).trim() : displayName;
    }

    private String extractState(String displayName) {
        if (displayName == null) return "";
        String[] parts = displayName.split(",");
        if (parts.length < 2) return "";
        String tail = parts[1].trim();
        String[] tokens = tail.split("\\s+");
        return tokens.length > 0 ? tokens[0] : "";
    }

    private String extractPostcode(String displayName) {
        if (displayName == null) return "";
        String[] tokens = displayName.split("\\s+");
        return tokens.length > 0 ? tokens[tokens.length - 1] : "";
    }
}
