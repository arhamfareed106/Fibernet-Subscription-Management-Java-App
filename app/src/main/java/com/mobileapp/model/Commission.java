package com.mobileapp.model;

import java.util.Date;

public class Commission {
    private int id;
    private int orderId;
    private int adminId;
    private int userId;
    private double amount;
    private Date date;
    private String description;

    public Commission() {
    }

    public Commission(int orderId, int adminId, int userId, double amount, String description) {
        this.orderId = orderId;
        this.adminId = adminId;
        this.userId = userId;
        this.amount = amount;
        this.date = new Date();
        this.description = description;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}