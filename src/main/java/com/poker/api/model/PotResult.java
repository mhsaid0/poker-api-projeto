package com.poker.api.model;

import java.util.List;

public class PotResult {
    private Pot pot;
    private List<PlayerGame> winners;

    public PotResult(Pot pot, List<PlayerGame> winners) {
        this.pot = pot;
        this.winners = winners;
    }

    public Pot getPot() {
        return pot;
    }

    public List<PlayerGame> getWinners() {
        return winners;
    }
}
