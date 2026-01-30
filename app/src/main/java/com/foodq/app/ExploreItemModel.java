package com.foodq.app;

public class ExploreItemModel {

    private String id;
    private String name;
    private double price;
    private String category;
    private int imageResId;

    private boolean available;
    private boolean promo;
    private double rating;
    private int kcal;

    // Firestore needs empty constructor
    public ExploreItemModel() {}

    // ✅ Constructor that matches your loadLocalMenu() (9 params)
    public ExploreItemModel(String id,
                            String name,
                            double price,
                            String category,
                            int imageResId,
                            boolean available,
                            boolean promo,
                            double rating,
                            int kcal) {

        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.imageResId = imageResId;
        this.available = available;
        this.promo = promo;
        this.rating = rating;
        this.kcal = kcal;
    }

    // GETTERS
    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getCategory() { return category; }
    public int getImageResId() { return imageResId; }
    public boolean isAvailable() { return available; }
    public boolean isPromo() { return promo; }
    public double getRating() { return rating; }
    public int getKcal() { return kcal; }

    // SETTERS
    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setPrice(double price) { this.price = price; }
    public void setCategory(String category) { this.category = category; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }
    public void setAvailable(boolean available) { this.available = available; }
    public void setPromo(boolean promo) { this.promo = promo; }
    public void setRating(double rating) { this.rating = rating; }
    public void setKcal(int kcal) { this.kcal = kcal; }
}
