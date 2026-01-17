package com.mobileapp.model;

public class SubscriptionPlan {
    private int id;
    private String planName;
    private double price; // Price in OMR
    private String description;
    private double commissionRate; // Commission rate for this plan

    public SubscriptionPlan() {
    }

    public SubscriptionPlan(String planName, double price, String description, double commissionRate) {
        this.planName = planName;
        this.price = price;
        this.description = description;
        this.commissionRate = commissionRate;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getCommissionRate() {
        return commissionRate;
    }

    public void setCommissionRate(double commissionRate) {
        this.commissionRate = commissionRate;
    }
}