package com.poker.api.service;

import org.springframework.stereotype.Service;

import com.poker.api.model.Game;
import com.poker.api.model.PlayerGame;
import com.poker.api.model.enums.GamePhase;

@Service
public class RoundService {
    public void moveToNextPhase(Game game) {
        game.nextPhase();
        resetRoundState(game);
    }
    private void resetRoundState(Game game) {
        game.setCurrentBet(0);
        game.setBettingRoundStarted(false);

        for (PlayerGame player : game.getPlayers()) {
            player.setCurrentBet(0);
            player.setActedThisRound(false);
        }

        if(game.getPhase() != GamePhase.SHOWDOWN) {
            game.setCurrentPlayerIndex ((game.getDealerIndex() + 1) % game.getPlayers().size());
        }
    }
}
