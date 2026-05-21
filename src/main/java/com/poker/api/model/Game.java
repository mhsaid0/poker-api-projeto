package com.poker.api.model;

import java.util.ArrayList;
import java.util.List;

import com.poker.api.model.enums.GamePhase;
import com.poker.api.model.enums.GameStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Transient;

@Entity
public class Game {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "game_id")
    private List<PlayerGame> players;
    
    @Transient
    private Deck deck;

    @Transient
    private List<Card> communityCards; 

    private GamePhase phase;
    private GameStatus status;
    private int currentPlayerIndex;
    private int lastPlayerToRaiseIndex;
    private boolean bettingRoundStarted;

    @Transient
    private List<Pot> pots = new ArrayList<>();
    
    private int currentBet;

    private int dealerIndex;
    private int smallBlindIndex;
    private int bigBlindIndex;

    private int smallBlindAmount = 10;
    private int bigBlindAmount = 20;

    public Game() {
        this.players = new ArrayList<>();
        this.deck = new Deck();
        this.communityCards = new ArrayList<>();
        this.phase = GamePhase.PRE_FLOP;
        this.currentPlayerIndex = 0;
        this.status = GameStatus.WAITING;
        pots.add(new Pot());
        this.currentBet = 0;

        deck.shuffle();
    }

    public Game(List<Player> playersFromDb){
        this();

        for (Player p : playersFromDb){
            this.players.add(new PlayerGame (p, 1000));
        }
    }

    public void dealCards(){
        for (PlayerGame player : players){ 
            Hand hand = new Hand();
            hand.addCard(deck.drawCard());
            hand.addCard(deck.drawCard());
            player.setHand(hand);
            player.setCurrentBet(0);
            
            player.setFolded(false);
            player.setAllIn(false);
            player.setActedThisRound(false);
        }
    }

    private void burnCard(){
        deck.drawCard();
    }

    public void dealFlop(){
        burnCard();
        communityCards.add(deck.drawCard());
        communityCards.add(deck.drawCard());
        communityCards.add(deck.drawCard());
    }

    public void dealTurn(){
        burnCard();
        communityCards.add(deck.drawCard());
    }

    public void dealRiver(){
        burnCard();
        communityCards.add(deck.drawCard());
    }

    public void resetBets(){
        currentBet = 0;

        for (PlayerGame player : players){
            player.setCurrentBet(0);
            player.setActedThisRound(false);
        }
    }

    public void nextPhase(){

        switch (phase){
            case PRE_FLOP:
                dealFlop();
                phase = GamePhase.FLOP;
                break;

            case FLOP:
                dealTurn();
                phase = GamePhase.TURN;
                break;

            case TURN:
                dealRiver();
                phase = GamePhase.RIVER;
                break;

            case RIVER:
                phase = GamePhase.SHOWDOWN;
                break;

            default:
                break;
        }

        if (isHeadsUp()) {
            currentPlayerIndex = bigBlindIndex;
        } else {
            currentPlayerIndex = (dealerIndex + 1) % players.size();
        }
    }

    public List<PlayerGame> getPlayers(){
        return players;
    }

    public List<Card> getCommunityCards() {
        return communityCards;
    }

    public GamePhase getPhase() {
        return phase;
    }

    public int getTotalPot() {
        return pots.stream().mapToInt(Pot :: getAmount).sum();
    }

    public int getCurrentBet() {
        return currentBet;
    }

    public void setCurrentBet(int value){
        this.currentBet = value;
    }

    public PlayerGame getCurrentPlayer(){
        if (players == null || players.isEmpty()){
            return null;
        }
        return players.get(currentPlayerIndex);
    }

    public void nextPlayer(){
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
    }

    public void addPlayer(Player player){
        if (this.players == null){
            this.players = new ArrayList<>();
        }

        boolean exists = this.players.stream().anyMatch(pg -> pg.getPlayer().getId().equals(player.getId()));

        if (exists) {
            throw new RuntimeException("Player já está no jogo");
        }

        PlayerGame playerGame = new PlayerGame();
        playerGame.setPlayer(player);
        playerGame.setChips(1000);

        this.players.add(playerGame);
    }

    public void setCurrentPlayerIndex(int currentPlayerIndex) {
        this.currentPlayerIndex = currentPlayerIndex;
    }

    public void setLastPlayerToRaiseIndex(int lastPlayerToRaiseIndex) {
        this.lastPlayerToRaiseIndex = lastPlayerToRaiseIndex;
    }

    public void setBettingRoundStarted(boolean bettingRoundStarted) {
        this.bettingRoundStarted = bettingRoundStarted;
    }

    public int getCurrentPlayerIndex(){
        return currentPlayerIndex;
    }

    public int getLastPlayerToRaiseIndex(){
        return lastPlayerToRaiseIndex;
    }

    public boolean isBettingRoundStarted(){
        return bettingRoundStarted;
    }

    public int getDealerIndex(){
        return dealerIndex;
    }

    public void setDealerIndex(int dealerIndex){
        this.dealerIndex = dealerIndex;
    }

    public int getSmallBlindIndex(){
        return smallBlindIndex;
    }

    public int bigBindIndex(){
        return bigBlindIndex;
    }

    public void applyBlinds(){

        int size = players.size();

        if (isHeadsUp()) {
            smallBlindIndex = dealerIndex;
            bigBlindIndex = (dealerIndex + 1) % size;
        } else {
            smallBlindIndex = (dealerIndex +1 ) % size;
            bigBlindIndex = (dealerIndex + 2) % size;
        }

        PlayerGame smallBlind = players.get(smallBlindIndex);
        PlayerGame bigBlind = players.get(bigBlindIndex);

        int sbAmount = Math.min(smallBlindAmount, smallBlind.getChips());
        smallBlind.setChips(smallBlind.getChips() - sbAmount);
        smallBlind.setCurrentBet(sbAmount);
        smallBlind.setTotalContribution(smallBlind.getTotalContribution() + sbAmount);

        int bbAmount = Math.min(bigBlindAmount, bigBlind.getChips());
        bigBlind.setChips(bigBlind.getChips() - bbAmount);
        bigBlind.setCurrentBet(bbAmount);
        bigBlind.setTotalContribution(bigBlind.getTotalContribution() + bbAmount);

        currentBet = bbAmount;

        if (isHeadsUp()) {
            currentPlayerIndex = dealerIndex;
        } else {
            currentPlayerIndex = (bigBlindIndex + 1) % size;
        }
    }

    public void moveDealer(){
        dealerIndex = (dealerIndex + 1) % players.size();
    }

    public Deck getDeck() {
        return deck;
    }

    public void setDeck(Deck deck) {
        this.deck = deck;
    }

    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }

    public int getBigBlindAmount() {
        return bigBlindAmount;
    }

    public List<Pot> getPots() {
        return pots;
    }

    public void setPots(List<Pot> pots){
        this.pots = pots;
    }

    public boolean isHeadsUp() {
        long activePlayers = players.stream().filter( p -> !p.isEliminated()).count();
        return activePlayers == 2;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }
}
