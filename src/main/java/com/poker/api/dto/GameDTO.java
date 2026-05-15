package com.poker.api.dto;

import java.util.List;
import java.util.stream.Collectors;

import com.poker.api.model.Game;

public class GameDTO {
    
    private List<PlayerGameDTO> players;
    private List<String> communityCards;
    private String phase;
    private int pot;
    private int currentBet;
    private int currentPlayerIndex;
    private PlayerGameDTO currentPlayer;

    public GameDTO(Game game){

        this.players = game.getPlayers().stream().map(PlayerGameDTO::new).collect(Collectors.toList());
        this.communityCards = game.getCommunityCards().stream().map(c -> c.getValor() + "-" + c.getNaipe()).collect(Collectors.toList());

        this.phase = game.getPhase().name();
        this.pot = game.getTotalPot();
        this.currentBet = game.getCurrentBet();

        if (game.getPlayers() != null && !game.getPlayers().isEmpty()){
            this.currentPlayerIndex = game.getCurrentPlayerIndex();
            this.currentPlayer = new PlayerGameDTO(game.getPlayers().get(game.getCurrentPlayerIndex()));
        } else {
            this.currentPlayerIndex = 0;
            this.currentPlayer = null;
        }
    }

    public List<PlayerGameDTO> getPlayers() {return players;}
    public List<String> getCommunityCards() {return communityCards;}
    public String getPhase() {return phase;}
    public int getPot() {return pot;}
    public int getCurrentBet() {return currentBet;}
}
