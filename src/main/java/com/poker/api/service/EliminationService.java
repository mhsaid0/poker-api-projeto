package com.poker.api.service;

import com.poker.api.model.Game;
import com.poker.api.model.PlayerGame;

public class EliminationService {
    public void eliminatePlayers(Game game) {
        for (PlayerGame player : game.getPlayers()) {
            if (player.getChips() <= 0 && !player.isAllIn()) {
                player.setEliminated(true);
            }
        }
    }
}
