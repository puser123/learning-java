package com.learning.java.designpattern.mediator;


import javax.print.attribute.standard.Media;
import java.util.ArrayList;
import java.util.List;

interface Colleague {
    void placeBid(int amount);
    void receiveNotifications(String message);
}
interface Mediator {

    void addColleague(Colleague colleague);
    void placeBid(Colleague colleague, int bidAmount);
}

class Bidder implements Colleague {

    private Mediator mediator;

    public Bidder(Mediator mediator) {
        this.mediator = mediator;
        mediator.addColleague(this);
    }

    @Override
    public void placeBid(int amount) {
        mediator.placeBid(this, amount);
    }

    @Override
    public void receiveNotifications(String message) {
        System.out.println("Notification : " + message);
    }
}
class AuctionEditor implements Mediator {
    List<Colleague> colleagues;

    public AuctionEditor() {
        this.colleagues = new ArrayList<>();
    }
    @Override
    public void addColleague(Colleague colleague) {
        this.colleagues.add(colleague);
    }

    @Override
    public void placeBid(Colleague colleague, int bidAmount) {
        // Notify other biders.
        this.colleagues.stream()
            .filter(v -> !v.equals(colleague))
            .forEach(v -> {
                v.receiveNotifications("Bid set by someone");
            });
    }
}

public class MediatorPattern {

    public static void main(String[] args) {
        Mediator auctionEditor =new AuctionEditor();
        Colleague bidder1 = new Bidder(auctionEditor);
        Colleague bidder2 = new Bidder(auctionEditor);
        Colleague bidder3 = new Bidder(auctionEditor);
        bidder3.placeBid(50);
    }
}
