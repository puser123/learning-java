package com.learning.java.dsa.atlassian.costexplorer.model;

import java.util.ArrayList;
import java.util.List;

public class Product {
    private String name;
    private List<Subscription> subscriptionList;

    public Product(String name) {
        this.name = name;
        this.subscriptionList = new ArrayList<>();
    }

    public  void addSubscription(Subscription subscription) {
        this.subscriptionList.add(subscription);
    }
}
