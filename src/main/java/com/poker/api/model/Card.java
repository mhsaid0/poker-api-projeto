package com.poker.api.model;

import java.util.Objects;

import com.poker.api.model.enums.Naipe;
import com.poker.api.model.enums.ValorCarta;

public class Card implements Comparable<Card> {
    private final ValorCarta valor;
    private final Naipe naipe;

    public Card(ValorCarta valor, Naipe naipe) {
        if (naipe == null || valor == null){
                throw new IllegalArgumentException("Valor e Naipe não podem ser nulos");
        } 
        this.valor = valor;
        this.naipe = naipe;
    }



    public ValorCarta getValor() {
        return valor;
    }

    public Naipe getNaipe() {
        return naipe;
    }
    
    @Override
    public int compareTo(Card other) {
        return Integer.compare(this.valor.getValor(), other.getValor().getValor());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Card card)) return false; 
        return valor == card.valor && naipe == card.naipe;
    }

    @Override
    public int hashCode() { 
        return Objects.hash(valor, naipe);
    }

    @Override
    public String toString() {
        return valor.getSimbolo() + " de " + naipe.getSimbolo();
    }
}
