package com.localrecs.model;

import java.util.List;

public class Place {
    private String id;
    private String name;
    private String category;
    private String categoryLabel;
    private double latitude;
    private double longitude;
    private String address;
    private String suburb;
    private String state;
    private String postcode;
    private Double rating;
    private Integer reviewCount;
    private String priceLevel;
    private String phone;
    private String website;
    private String photoUrl;
    private List<String> openingHours;
    private boolean openNow;
    private double distanceKm;
    private List<Review> topReviews;

    public Place() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCategoryLabel() { return categoryLabel; }
    public void setCategoryLabel(String categoryLabel) { this.categoryLabel = categoryLabel; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getSuburb() { return suburb; }
    public void setSuburb(String suburb) { this.suburb = suburb; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPostcode() { return postcode; }
    public void setPostcode(String postcode) { this.postcode = postcode; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public Integer getReviewCount() { return reviewCount; }
    public void setReviewCount(Integer reviewCount) { this.reviewCount = reviewCount; }

    public String getPriceLevel() { return priceLevel; }
    public void setPriceLevel(String priceLevel) { this.priceLevel = priceLevel; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public List<String> getOpeningHours() { return openingHours; }
    public void setOpeningHours(List<String> openingHours) { this.openingHours = openingHours; }

    public boolean isOpenNow() { return openNow; }
    public void setOpenNow(boolean openNow) { this.openNow = openNow; }

    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }

    public List<Review> getTopReviews() { return topReviews; }
    public void setTopReviews(List<Review> topReviews) { this.topReviews = topReviews; }

    public static class Review {
        private String author;
        private double rating;
        private String text;
        private String relativeTime;

        public Review() {}

        public Review(String author, double rating, String text, String relativeTime) {
            this.author = author;
            this.rating = rating;
            this.text = text;
            this.relativeTime = relativeTime;
        }

        public String getAuthor() { return author; }
        public void setAuthor(String author) { this.author = author; }

        public double getRating() { return rating; }
        public void setRating(double rating) { this.rating = rating; }

        public String getText() { return text; }
        public void setText(String text) { this.text = text; }

        public String getRelativeTime() { return relativeTime; }
        public void setRelativeTime(String relativeTime) { this.relativeTime = relativeTime; }
    }
}
