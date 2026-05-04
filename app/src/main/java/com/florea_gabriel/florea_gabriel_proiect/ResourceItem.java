package com.florea_gabriel.florea_gabriel_proiect;

public class ResourceItem {
    private String title;
    private String description;
    private String category;
    private String url;
    private float rating;

    public ResourceItem() {}

    public ResourceItem(String title, String description, String category, String url, float rating) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.url = url;
        this.rating = rating;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }
}
