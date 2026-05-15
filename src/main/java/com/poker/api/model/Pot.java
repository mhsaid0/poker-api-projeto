package com.poker.api.model;

import java.util.ArrayList;
import java.util.List;

public class Pot {
    
    private int amount;
    private List<PlayerGame> eligiblePlayers = new ArrayList<>();

    public Pot() {

    }

    public Pot (int amount, List<PlayerGame> eligiblePlayers) {
        this.amount = amount;
        this.eligiblePlayers = eligiblePlayers;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount){
        this.amount = amount;
    }

    public List<PlayerGame> getEligiblePlayers() {
        return eligiblePlayers;
    }

    public void setEligiblePleyers (List<PlayerGame> eligiblePlayers){
        this.eligiblePlayers = eligiblePlayers;
    }
}
