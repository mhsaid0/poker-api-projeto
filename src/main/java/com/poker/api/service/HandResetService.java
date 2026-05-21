package com.poker.api.service;

import org.springframework.stereotype.Service;

import com.poker.api.model.Deck;
import com.poker.api.model.Game;
import com.poker.api.model.PlayerGame;
import com.poker.api.model.Pot;
import com.poker.api.model.enums.GamePhase;

@Service
public class HandResetService {
    public void reset(Game game) {
        game.getCommunityCards().clear();
        game.setDeck(new Deck());
        game.getDeck().shuffle();
        game.setPhase(GamePhase.PRE_FLOP);
        game.setCurrentBet(0);
        game.setBettingRoundStarted(false);
        game.getPots().clear();
        game.getPots().add(new Pot());

        for (PlayerGame player : game.getPlayers()){
            if (player.isEliminated()) {
                continue;
            }

            player.setHand(null);
            player.setFolded(false);
            player.setAllIn(false);
            player.setCurrentBet(0);
            player.setTotalContribution(0);
            player.setActedThisRound(false);
        }
    }
}
