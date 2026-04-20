package com.poker.api.model;

import java.util.Objects;

import com.poker.api.model.enums.Naipe;
import com.poker.api.model.enums.ValorCarta;

public class Cards implements Comparable<Cards> {
    private final ValorCarta valor;
    private final Naipe naipe;

    public Cards(ValorCarta valor, Naipe naipe) {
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
    public int compareTo(Cards other) {
        return Integer.compare(this.valor.getValor(), other.getValor().getValor());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cards cards)) return false;
        return valor == cards.valor && naipe == cards.naipe;
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor, naipe);
    }

    //Representação da forma bonita
    @Override
    public String toString() {
        return valor.getSimbolo() + " de " + naipe.getSimbolo();
    }
}
