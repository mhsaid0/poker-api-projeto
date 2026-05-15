package com.poker.api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.poker.api.model.PlayerGame;
import com.poker.api.model.Pot;

@Service
public class PotService {
    public void splitPot(Pot pot, List<PlayerGame> winners) {
        if (winners.isEmpty()) return;

        int splitAmount = pot.getAmount() / winners.size();

        for (PlayerGame winner : winners){
            winner.setChips(winner.getChips() + splitAmount);
        }
    }
}
