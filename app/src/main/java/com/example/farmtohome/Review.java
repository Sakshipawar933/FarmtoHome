package com.example.farmtohome;
public class Review {

    private String userName;
    private String comment;
    private float rating;

    public Review() {
        // required empty constructor
    }

    public Review(String userName, String comment, float rating) {
        this.userName = userName;
        this.comment = comment;
        this.rating = rating;
    }

    public String getUserName() {
        return userName;
    }

    public String getComment() {
        return comment;
    }

    public float getRating() {
        return rating;
    }
}