package com.example.farmtohome;

public class OrderModel {

    String orderId,
            productName,
            price,
            quantity,
            customerName,
            customerPhone,
            customerAddress,
            customerId,
            farmerId,
            productImage,
            status,

    // FARMER DETAILS
    farmerName,
            farmerPhone,
            farmerEmail,

    // TRACKING TIMES
    orderPlacedTime,
            confirmedTime,
            shippedTime,
            outForDeliveryTime,
            deliveredTime;

    public OrderModel() {
    }

    public String getOrderId() {
        return orderId;
    }

    public String getProductName() {
        return productName;
    }

    public String getPrice() {
        return price;
    }

    public String getQuantity() {
        return quantity;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public String getCustomerAddress() {
        return customerAddress;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getFarmerId() {
        return farmerId;
    }

    public String getProductImage() {
        return productImage;
    }

    public String getStatus() {
        return status;
    }



    public String getFarmerName() {
        return farmerName;
    }

    public String getFarmerPhone() {
        return farmerPhone;
    }

    public String getFarmerEmail() {
        return farmerEmail;
    }


    public String getOrderPlacedTime() {
        return orderPlacedTime;
    }

    public String getConfirmedTime() {
        return confirmedTime;
    }

    public String getShippedTime() {
        return shippedTime;
    }

    public String getOutForDeliveryTime() {
        return outForDeliveryTime;
    }

    public String getDeliveredTime() {
        return deliveredTime;
    }
}