package com.poker.api.model;


import jakarta.persistence.*;

@Entity 
@Table(name = "players") 
public class Player {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    private Long id;

    @Column(nullable = false) 
    private String name;

    private Integer chips;

    public Player() { 
    }

    public Player(String name, Integer chips) {
        this.name = name;
        this.chips = chips;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getChips() {
        return chips;
    }

    public void setChips(int chips) {
        this.chips = chips;
    }
}
