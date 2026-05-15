package com.poker.api.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.poker.api.model.enums.Naipe;
import com.poker.api.model.enums.ValorCarta;

public class Deck {

    private List<Card> cards = new ArrayList<>();

    public Deck(){
        for (Naipe naipe : Naipe.values()){ 
            for (ValorCarta valor : ValorCarta.values()){ 
                cards.add(new Card(valor, naipe));
           }
        }
    }


    public void shuffle(){
        Collections.shuffle(cards);
    }

    public Card drawCard(){
        if (cards.isEmpty()){
           throw new IllegalStateException("Baralho Vazio");
        }
        return cards.remove(0); 
    }
}