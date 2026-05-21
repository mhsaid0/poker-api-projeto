package com.poker.api.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.poker.api.model.Game;
import com.poker.api.model.PlayerGame;
import com.poker.api.model.Pot;

@Service
public class PotService {
    public void buildSidePots(Game game) {
        game.getPots().clear();
        List<PlayerGame> contributors = game.getPlayers().stream().filter(p -> p.getTotalContribution() > 0)
        .sorted(Comparator.comparingInt(PlayerGame::getTotalContribution)).collect(Collectors.toList());
    

        if (contributors.isEmpty()) {
            return;
        }

        int previousContribution = 0;

        for (int i = 0; i < contributors.size(); i++) {
            PlayerGame currentPlayer = contributors.get(i);
            int currentContribution = currentPlayer.getTotalContribution();

            int layer = currentContribution - previousContribution;
            if (layer <= 0) {
                continue;
            }

            List<PlayerGame> eligiblePlayers = contributors.subList(i, contributors.size());

            int potAmount = layer * eligiblePlayers.size();
            Pot pot = new Pot();
            pot.setAmount(potAmount);
            pot.setEligiblePlayers( new ArrayList<>(eligiblePlayers));

            game.getPots().add(pot);
            previousContribution = currentContribution;
        }
    }
}
