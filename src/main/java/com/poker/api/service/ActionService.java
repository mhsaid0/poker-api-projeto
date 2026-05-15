package com.poker.api.service;

import org.springframework.stereotype.Service;

import com.poker.api.model.Game;
import com.poker.api.model.PlayerGame;
import com.poker.api.model.enums.PlayerAction;

@Service
public class ActionService {
    public void executeAction (Game game, PlayerGame player, PlayerAction action, int amount) {
        switch (action) {
            case FOLD:
                player.setFolded(true);
                break;
            
            case CHECK:
                if (game.getCurrentBet() != player.getCurrentBet()) {
                    throw new RuntimeException("Não pode dar CHECK");
                }
                break;
            
            case CALL:
                int toCall = game.getCurrentBet() - player.getCurrentBet();
                int callAmount = Math.min(toCall, player.getChips());
                player.setChips (player.getChips() - callAmount);
                player.setCurrentBet (player.getCurrentBet() + callAmount);

                if (player.getChips () == 0) {
                    player.setAllIn(true);
                }
                break;
            
            case RAISE:
                int newBet = game.getCurrentBet() + amount;
                int diff = newBet - player.getCurrentBet();
                int raiseAmount = Math.min (diff, player.getChips());
                player.setChips (player.getChips() - raiseAmount);
                player.setCurrentBet (player.getCurrentBet() + raiseAmount);
                game.setCurrentBet (player.getCurrentBet());

                if (player.getChips() == 0) {
                    player.setAllIn(true);
                }
                break;
        }
        player.setActedThisRound(true);
    }
}
