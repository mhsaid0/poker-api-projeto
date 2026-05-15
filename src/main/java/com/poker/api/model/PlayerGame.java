package com.poker.api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Transient;

@Entity
public class PlayerGame {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    private Player player;
    
    @Transient
    private Hand hand;

    private int chips;
    private int currentBet;
    private int totalContribution;
    private boolean folded;
    private boolean allIn;
    private boolean eliminated;
    private boolean sittingOut;
    private boolean actedThisRound;

    public PlayerGame(){
    }

    public PlayerGame(Player player, int chips) {
        this.player = player;
        this.chips = chips;
    }

    public Player getPlayer() {
        return player;
    }

    public Hand getHand() {
        return hand;
    }

    public int getChips() {
        return chips;
    }

    public int getCurrentBet() {
        return currentBet;
    }

    public void setHand(Hand hand) {
        this.hand = hand;
    }

    public void setChips(int chips) {
        this.chips = chips;
    }

    public void setCurrentBet(int currentBet) {
        this.currentBet = currentBet;
    }

    public String getName(){
        return player.getName();
    }

    public void addCard(Card card){
        this.hand.addCard(card);
    }

    public void setPlayer(Player player){
        this.player = player;
    }

    public boolean isAllIn() {
        return allIn;
    }

    public void setAllIn(boolean allIn) {
        this.allIn = allIn;
    }

    public int getTotalContribution() {
        return totalContribution;
    }

    public void setTotalContribution(int totalContribution) {
        this.totalContribution = totalContribution;
    }

    public boolean canAct(){
        return !folded && !allIn && !eliminated && !sittingOut && chips > 0;
    }

    public boolean isInHand() {
        return !folded && !eliminated;
    }

    public boolean isFolded() {
        return folded;
    }

    public void setFolded(boolean folded) {
        this.folded = folded;
    }

    public boolean isEliminated() {
        return eliminated;
    }

    public void setEliminated(boolean eliminated) {
        this.eliminated = eliminated;
    }

    public boolean isSittingOut() {
        return sittingOut;
    }

    public void setSittingOut(boolean sittingOut) {
        this.sittingOut = sittingOut;
    }

    public boolean isActedThisRound() {
        return actedThisRound;
    }

    public void setActedThisRound(boolean actedThisRound) {
        this.actedThisRound = actedThisRound;
    }
}
