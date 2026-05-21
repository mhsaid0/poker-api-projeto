package com.poker.api.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.poker.api.model.*;
import com.poker.api.model.enums.GamePhase;
import com.poker.api.model.enums.GameStatus;
import com.poker.api.model.enums.PlayerAction;
import com.poker.api.repository.PlayerRepository;

@Service
public class GameService {

    private final PlayerRepository playerRepository;
    private final TurnService turnService;
    private final ActionService actionService;
    private final WinnerService winnerService;
    private final Map<Long, Game> games = new HashMap<>();
    private final EliminationService eliminationService;
    private final AutoShowdownService autoShowdownService;
    private final HandResetService handResetService;
    private final GameFinishService gameFinishService;
    private Long currentId = 1L;

    @Autowired
    public GameService(PlayerRepository playerRepository, TurnService turnService, 
        ActionService actionService, WinnerService winnerService, EliminationService eliminationService, 
        AutoShowdownService autoShowdownService, HandResetService handResetService, GameFinishService gameFinishService){
        this.playerRepository = playerRepository;
        this.turnService = turnService;
        this.actionService = actionService;
        this.winnerService = winnerService;
        this.eliminationService = eliminationService;
        this.autoShowdownService = autoShowdownService;
        this.handResetService = handResetService;
        this.gameFinishService = gameFinishService;
    }

    public Game startGame(){
        Game game = new Game(); 
        Long gameId = currentId;
        games.put(gameId, game);
        currentId++;
        return game;
    }

    public Game getGame(Long gameId){
        Game game = games.get(gameId);

        if (game == null){
            throw new RuntimeException("Game não encontrado: " + gameId);
        }

        return game;
    }

    public Game addPlayerToGame(Long gameId, Long playerId){
        Game game = getGame(gameId);
        Player player = playerRepository.findById(playerId).orElseThrow(() -> new RuntimeException("Player não encontrado"));
        game.addPlayer(player);
        return game;
    }

    public Game dealCards(Long gameId){
        Game game = getGame(gameId);
        game.dealCards();

        if (game.getPlayers().size() < 2){
            throw new RuntimeException("Precisa de pelo menos 2 jogadores para iniciar");
        }
        
        game.dealCards();
        game.applyBlinds();
        game.setStatus(GameStatus.RUNNING);
        return game;
    }

    public Game playerAction(Long gameId, Long playerId, PlayerAction action, int amount){
        Game game = getGame(gameId);
        boolean anyPlayerCanAct = game.getPlayers().stream().anyMatch(PlayerGame :: canAct);

        if (game.getStatus() == GameStatus.FINISHED) {
            throw new RuntimeException("O jogo já terminou");
        }

        if (!anyPlayerCanAct) {
            throw new RuntimeException("Todos os jogadores estão de ALL-IN");
        }

        if(!turnService.isPlayersTurn(game, playerId)){
            throw new RuntimeException("Não é a vez desse jogador");
        }

        PlayerGame player = game.getPlayers().stream().filter(p -> p.getPlayer().getId().equals(playerId))
        .findFirst().orElseThrow(() -> new RuntimeException("Player não está no jogo"));
        actionService.executeAction(game, player, action, amount);
        turnService.advanceTurn(game);

        if (turnService.isBettingRoundComplete(game)){
            game.nextPhase();
            game.resetBets();
        }

        if (game.getPhase() == GamePhase.SHOWDOWN) {
            winnerService.decideWinners(game);
            eliminationService.eliminatePlayers(game);
            startNextHand(game);
        }

        if (shouldAutoShowdown(game)) {
            autoShowdownService.run(game);
            winnerService.decideWinners(game);
            eliminationService.eliminatePlayers(game);
        }

        if (gameFinishService.isGameFinished(game)) {
            gameFinishService.finishGame(game);
            return game;
        }

        return game;
    }

    public Game nextPhase(Long gameId) {
        Game game = getGame(gameId);
        game.nextPhase();
        game.resetBets();
        return game;
    }

    private void startNextHand(Game game) {
        handResetService.reset(game);
        game.moveDealer();
        game.getCommunityCards().clear();
        game.setDeck(new Deck());
        game.getDeck().shuffle();
        game.setPhase(GamePhase.PRE_FLOP);
        game.dealCards();
        game.applyBlinds();
    }

    private boolean shouldAutoShowdown(Game game) {
        long playersAbleToAct = game.getPlayers().stream().filter(PlayerGame :: canAct).count();
        return playersAbleToAct <= 1;
    }
}