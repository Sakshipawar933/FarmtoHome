package com.example.farmtohome;

public class ProductModel {

    String name, price, quantity, farmerId;

    public ProductModel() {
    }

    public ProductModel(String name, String price,
                        String quantity, String farmerId) {

        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.farmerId = farmerId;
    }

    public String getName() {
        return name;
    }

    public String getPrice() {
        return price;
    }

    public String getQuantity() {
        return quantity;
    }

    public String getFarmerId() {
        return farmerId;
    }
}