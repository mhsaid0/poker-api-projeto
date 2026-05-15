package com.poker.api.dto;

import java.util.List;
import java.util.stream.Collectors;

import com.poker.api.model.PlayerGame;

public class PlayerGameDTO {
    
    private Long id;
    private String name;
    private int chips;
    private boolean active;
    private int currentBet;
    private List<String> hand;

    public PlayerGameDTO(PlayerGame pg){
        this.id = pg.getPlayer().getId();
        this.name = pg.getPlayer().getName();
        this.chips = pg.getChips();
        this.currentBet = pg.getCurrentBet();

        if (pg.getHand() != null) {
            this.hand = pg.getHand().getCards().stream().map(card -> card.toString()).toList();
        } else {
            this.hand = List.of();
        }
    }

    public Long getId() {return id;}
    public String getName() {return name;}
    public int getChips() {return chips;}
    public boolean isActive() {return active;}
    public int getCurrentBet() {return currentBet;}
    public List<String> getHand() {return hand;}
}
