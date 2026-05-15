package com.poker.api.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.poker.api.model.Card;
import com.poker.api.model.Game;
import com.poker.api.model.HandResult;
import com.poker.api.model.PlayerGame;

@Service
public class WinnerService {
    private final HandEvaluator handEvaluator;

    @Autowired
    public WinnerService(HandEvaluator handEvaluator){
        this.handEvaluator = handEvaluator;
    }

    public void handleShowdown(Game game) {
        List<PlayerGame> winners = determineWinners(game);
        int totalPot = game.getTotalPot();

        int splitAmount = totalPot / winners.size();

        for (PlayerGame winner : winners) {
            winner.setChips(winner.getChips());
        }
    }

    public List<PlayerGame> determineWinners(Game game){
        List<PlayerGame> winners = new ArrayList<>();
        HandResult bestResult = null;

        for(PlayerGame player : game.getPlayers()){
            if (player.isFolded()) continue;

            List<Card> allCards = new ArrayList<>();

            allCards.addAll(player.getHand().getCards());
            allCards.addAll(game.getCommunityCards());

            HandResult result = handEvaluator.evaluate(allCards);

            if (bestResult == null) {
                bestResult = result;
                winners.clear();
                winners.add(player);
                continue;
            }
            int compare = result.compareTo(bestResult);

            if (compare > 0) {
                bestResult = result;
                winners.clear();
                winners.add(player);
            } else if (compare == 0) winners.add(player);
        }
        return winners;
    }
}
