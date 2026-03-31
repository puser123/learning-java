package com.learning.java.dsa.atlassian.costexplorer.model;

public class Subscription {
    private SubscriptionType type;
    private Double price;

    public  Subscription(SubscriptionType type, Double price) {
        this.type = type;
        this.price = price;
    }

    public Double getPrice() {
        return price;
    }

    public SubscriptionType getType() {
        return type;
    }
}
