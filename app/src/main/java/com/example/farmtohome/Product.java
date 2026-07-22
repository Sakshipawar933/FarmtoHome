package com.example.farmtohome;

public class Product {

    String productId,
            name,
            price,
            quantity,
            unit,
            imageUrl,
            farmerId,
            category;

    boolean outOfStock;
    float averageRating;
    int totalRatings;

    // EMPTY CONSTRUCTOR (IMPORTANT FOR FIREBASE)
    public Product() {
        this.name = "";
        this.price = "";
        this.quantity = "";
        this.unit = "";
        this.imageUrl = "";
        this.farmerId = "";
        this.category = "";
    }

    // GETTERS
    public String getProductId() {
        return productId != null ? productId : "";
    }

    public String getName() {
        return name != null ? name : "";
    }

    public String getPrice() {
        return price != null ? price : "";
    }

    public String getQuantity() {
        return quantity != null ? quantity : "";
    }

    public String getUnit() {
        return (unit == null || unit.isEmpty()) ? "kg" : unit;
    }

    public String getImageUrl() {
        return imageUrl != null ? imageUrl : "";
    }

    public String getCategory() {
        return category != null ? category : "";
    }

    public boolean isOutOfStock() {
        return outOfStock;
    }

    public float getAverageRating() {
        return averageRating;
    }

    public int getTotalRatings() {
        return totalRatings;
    }


    public String getFarmerId() {
        return farmerId != null ? farmerId : "";
    }

    // SETTERS
    public void setProductId(String productId) {
        this.productId = productId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setFarmerId(String farmerId) {
        this.farmerId = farmerId;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setOutOfStock(boolean outOfStock) {
        this.outOfStock = outOfStock;
    }

    public void setAverageRating(float averageRating) {
        this.averageRating = averageRating;
    }

    public void setTotalRatings(int totalRatings) {
        this.totalRatings = totalRatings;
    }
}