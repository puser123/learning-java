package com.learning.java.dsa.atlassian.costexplorer;



import com.learning.java.dsa.atlassian.costexplorer.model.Customer;
import com.learning.java.dsa.atlassian.costexplorer.model.Subscription;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 *  {TRIAL, 0},
 *
 *   {BASIC, 9.99},
 *
 *   {STANDARD, 49.99},
 *
 *   {PREMIUM, 249.99}
 *
 *
    Subscription ->

 // {planId, startDate, endDate, planAfterTrial}

 */
class Tuple<T1, T2> {
    T1 t1 ;
    T2 t2;
    public Tuple(T1 t1, T2 t2) {
        this.t1 = t1;
        this.t2 = t2;
    }

    public T2 getT2() {
        return t2;
    }

    public T1 getT1() {
        return t1;
    }
}
public class CostExplorerImpl implements CostExplorer {

    private Customer customer;
    private Double annualCost;
    private List<Double> monthlyCost;
    private List<Tuple<Subscription, String>> subscriptionAndStartDate;


    public CostExplorerImpl(Customer customer, List<Tuple<Subscription, String>> subscriptionAndStartDate) {
        this.customer =customer;

        this.subscriptionAndStartDate = subscriptionAndStartDate;
    }

    @Override
    public List<Double> monthlyCostList() {
        // "2022-03-10”
        // Calculate the monthly cost list.

        Double[] monthlyCostValue = new Double[12];
        for(int i=0;i<12;i++) {
            monthlyCostValue[i] = 0.0;
        }

        for(int i=0;i<this.subscriptionAndStartDate.size();i++) {
            LocalDate localDate = LocalDate.parse(this.subscriptionAndStartDate.get(i).getT2(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            double priceOfSubscription = this.subscriptionAndStartDate.get(i).getT1().getPrice();
            int startMonth = localDate.getMonthValue();
            int startDay = localDate.getDayOfMonth();
            monthlyCostValue[startMonth - 1] += (priceOfSubscription/30) * (30 - startDay + 1);
            for(int j = startMonth; j < 12;j++) {
                monthlyCostValue[j] = priceOfSubscription;
            }
        }

        double annualCostValue = 0.0;
        for(int i=0;i<12;i++) {
            annualCostValue += monthlyCostValue[i];
        }

        this.annualCost = annualCostValue;
        this.monthlyCost = Arrays.stream(monthlyCostValue).collect(Collectors.toList());
        return this.monthlyCost;

    }

    @Override
    public Double annualCost() {
        return this.annualCost;
    }
}
