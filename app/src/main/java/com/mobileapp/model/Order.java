package com.mobileapp.model;

import java.util.Date;

public class Order {
    private int id;
    private int userId;
    private String customerName;
    private String customerMobile;
    private String customerAddress;
    private String subscriptionPlan;
    private String additionalNotes;
    private String status; // "pending", "active", "approved", "rejected"
    private Date orderDate;
    private String adminNotes;
    private double commission; // Commission amount for this order

    public Order() {
    }

    public Order(int userId, String customerName, String customerMobile, String customerAddress, 
                 String subscriptionPlan, String additionalNotes) {
        this.userId = userId;
        this.customerName = customerName;
        this.customerMobile = customerMobile;
        this.customerAddress = customerAddress;
        this.subscriptionPlan = subscriptionPlan;
        this.additionalNotes = additionalNotes;
        this.status = "pending"; // Default status
        this.orderDate = new Date();
        this.adminNotes = "";
        this.commission = 0.0;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerMobile() {
        return customerMobile;
    }

    public void setCustomerMobile(String customerMobile) {
        this.customerMobile = customerMobile;
    }

    public String getCustomerAddress() {
        return customerAddress;
    }

    public void setCustomerAddress(String customerAddress) {
        this.customerAddress = customerAddress;
    }

    public String getSubscriptionPlan() {
        return subscriptionPlan;
    }

    public void setSubscriptionPlan(String subscriptionPlan) {
        this.subscriptionPlan = subscriptionPlan;
    }

    public String getAdditionalNotes() {
        return additionalNotes;
    }

    public void setAdditionalNotes(String additionalNotes) {
        this.additionalNotes = additionalNotes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(Date orderDate) {
        this.orderDate = orderDate;
    }

    public String getAdminNotes() {
        return adminNotes;
    }

    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }

    public double getCommission() {
        return commission;
    }

    public void setCommission(double commission) {
        this.commission = commission;
    }
}