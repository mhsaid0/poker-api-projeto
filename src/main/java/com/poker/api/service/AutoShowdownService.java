package com.poker.api.service;

import com.poker.api.model.Game;
import com.poker.api.model.enums.GamePhase;

public class AutoShowdownService {
    public void run(Game game) {
        while (game.getPhase() != GamePhase.SHOWDOWN) {
            game.nextPhase();
        }
    }
}
