package com.poker.api.model.enums;

public enum Naipe {

    /*COPAS("♥"),
    OUROS("♦"),
    PAUS("♣"),
    ESPADAS("♠");*/

    COPAS("COPAS"),
    OUROS("OURO"),
    PAUS("PAUS"),
    ESPADAS("ESPADA");

    private final String simbolo;

    Naipe(String simbolo) {
        this.simbolo = simbolo;
    }

    public String getSimbolo() {
        return simbolo;
    }
}