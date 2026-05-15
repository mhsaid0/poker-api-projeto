package com.poker.api.service;

import org.springframework.stereotype.Service;

import com.poker.api.model.Game;
import com.poker.api.model.PlayerGame;

@Service
public class TurnService {
    
    public boolean isPlayersTurn(Game game, Long playerId){
        PlayerGame current = game.getPlayers().get(game.getCurrentPlayerIndex());
        return current.getPlayer().getId().equals(playerId);
    }

    public int findNextPlayerWhoCanAct(Game game, int start){
        int size = game.getPlayers().size();

        int index = start;

        do {
            index = (index +1) % size;

            if (game.getPlayers().get(index).canAct()) {
                return index;
            }
        } while (index != start);

        return start;
    }

    public void advanceTurn(Game game){
        int next = findNextPlayerWhoCanAct(game, game.getCurrentPlayerIndex());
        game.setCurrentPlayerIndex(next);
    }

    public boolean isBettingRoundComplete(Game game){

        for(PlayerGame pg : game.getPlayers()){

            if (!pg.canAct()) continue;
            if (!pg.isActedThisRound()) return false;
            if(pg.getCurrentBet() != game.getCurrentBet()) return false;
        }
        return true;
    }
}
