package com.poker.api.service;

import org.springframework.stereotype.Service;

import com.poker.api.model.Game;
import com.poker.api.model.PlayerGame;
import com.poker.api.model.enums.GameStatus;

@Service
public class GameFinishService {
    public boolean isGameFinished(Game game) {
        long alivePlayers = game.getPlayers().stream().filter( p -> !p.isEliminated()).count();
        return alivePlayers <= 1;
    }

    public PlayerGame getWinner(Game game) {
        return game.getPlayers().stream().filter( p -> !p.isEliminated()).findFirst().orElse(null);
    }

    public void finishGame(Game game) {
        game.setStatus(GameStatus.FINISHED);
    }
}
