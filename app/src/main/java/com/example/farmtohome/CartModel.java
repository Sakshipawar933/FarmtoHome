package com.example.farmtohome;

public class CartModel {

    private String productId;
    private String name;
    private String price;
    private String quantity;
    private String unit;
    private String imageUrl;
    private String farmerId;

    private int cartQuantity;

    public CartModel() {
    }

    public CartModel(String productId,
                     String name,
                     String price,
                     String quantity,
                     String unit,
                     String imageUrl,
                     String farmerId,
                     int cartQuantity) {

        this.productId = productId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.unit = unit;
        this.imageUrl = imageUrl;
        this.farmerId = farmerId;
        this.cartQuantity = cartQuantity;
    }

    // GETTERS (SAFE)

    public String getProductId() {
        return productId != null ? productId : "";
    }

    public String getName() {
        return name != null ? name : "";
    }

    public String getPrice() {
        return price != null ? price : "0";
    }

    public String getQuantity() {
        return quantity != null ? quantity : "0";
    }

    public String getUnit() {
        return (unit == null || unit.isEmpty()) ? "kg" : unit;
    }

    public String getImageUrl() {
        return imageUrl != null ? imageUrl : "";
    }

    public String getFarmerId() {
        return farmerId != null ? farmerId : "";
    }

    public int getCartQuantity() {
        return cartQuantity;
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

    public void setCartQuantity(int cartQuantity) {
        this.cartQuantity = cartQuantity;
    }
}