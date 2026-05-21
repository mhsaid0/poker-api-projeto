package com.poker.api.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.poker.api.model.Card;
import com.poker.api.model.Game;
import com.poker.api.model.HandResult;
import com.poker.api.model.PlayerGame;
import com.poker.api.model.Pot;
import com.poker.api.model.PotResult;

@Service
public class WinnerService {
    private final HandEvaluator handEvaluator;

    public WinnerService (HandEvaluator handEvaluator) {
            this.handEvaluator = handEvaluator;
    }
    

    public List<PotResult> decideWinners(Game game) {
        List<PotResult> results = new ArrayList<>();

        for (Pot pot : game.getPots()) {
            List<PlayerGame> winners = determinePotWinners(game, pot);
            distributePot(pot, winners);
            results.add(new PotResult(pot, winners));
        }
        return results;
    }

    private List<PlayerGame> determinePotWinners(Game game, Pot pot) {
        List<PlayerGame> winners = new ArrayList<>();
        HandResult bestResult = null;

        for (PlayerGame player: pot.getEligiblePlayers()) {
            if (player.isFolded()) {
                continue;
            }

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

            int comparison = result.compareTo(bestResult);

            if (comparison > 0) {
                bestResult = result;
                winners.clear();
                winners.add(player);
            } else if (comparison == 0) {
                winners.add(player);
            }
        }
        return winners;
    }

    private void distributePot(Pot pot, List<PlayerGame> winners) {
        if (winners.isEmpty()) {
            return;
        }

        int splitAmount = pot.getAmount()/winners.size();

        for (PlayerGame winner : winners) {
            winner.setChips (winner.getChips() + splitAmount);
        }
    }
}
