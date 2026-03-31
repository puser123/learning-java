package com.learning.java.dsa.atlassian.costexplorer;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.



import com.learning.java.dsa.atlassian.costexplorer.model.Customer;
import com.learning.java.dsa.atlassian.costexplorer.model.Product;
import com.learning.java.dsa.atlassian.costexplorer.model.Subscription;
import com.learning.java.dsa.atlassian.costexplorer.model.SubscriptionType;

import java.util.Arrays;
import java.util.List;

/**
 * Return monthly cost.
 * - Jan to Dec , total cost.
 *
 * Customer
 *
 *CostExplorer ->
 *
 *   monthlyCostList(): Array/List of size 12 filled with cost incurred in each month of the unit year
 *
 *   annualCost(): Total cost in a unit year
 * [
 *   {BASIC, 9.99},
 *   {STANDARD, 49.99},
 *   {PREMIUM, 249.99}
 * ]
 *
 * //  Customer subscription information
 *
 * Customer -> C1
 * Product ->
 *  Name -> Jira
 *  Subscription -> [ BASIC, "2022-03-10”  ] //  { planId, startDate }, date in YYYY-MM-DD format
 *
 *
 *
 * Imagine you’re working on payments team at Atlassian.
 * Customer subscribes to Jira and is interested in exploring how much it’ll cost them to keep using the product for the rest of the year.
 * Customer subscribes to Jira and is interested in exploring how much it’ll cost them to keep using the product for the rest of the year.
 *
 * Your task is to develop a CostExplorer that calculates
 * the total cost a customer has to pay in a unit year.
 *
 * This means that at any day of the year they should be able to get a provisional report giving monthly/yearly cost estimates.
 *
 * Cost Explorer should be able to provide a report of -
 * Monthly cost (Generate a bill for each month, including bill amount for future months for the unit year)
 * Yearly cost estimates (for the unit year)
 *
 */
public class Main {
    public static void main(String[] args) {
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        Customer customer = new Customer("first customer");
        Product product = new Product("Jira");
        Subscription trial  = new Subscription(SubscriptionType.TRIAL,  0.0);
        Subscription basic  = new Subscription(SubscriptionType.BASIC, 9.99);
        Subscription standard  = new Subscription(SubscriptionType.STANDARD, 49.99);
        Subscription premimum  = new Subscription(SubscriptionType.PREMIMUM,  249.99);
// [ TRIAL, "2022-03-10”, "2022-07-31", "PREMIUM" ]

        List<Tuple<Subscription, String>> subscriptions = Arrays.asList(new Tuple(basic, "2022-03-10"),
                new Tuple<>(premimum, "2022-07-15"));

        CostExplorer costExplorer = new CostExplorerImpl(customer,subscriptions);
        System.out.println(costExplorer.monthlyCostList());
        System.out.println(costExplorer.annualCost());
    }
}