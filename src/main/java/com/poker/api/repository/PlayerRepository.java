package com.poker.api.repository;

import org.springframework.stereotype.Repository;

import com.poker.api.model.Player;

import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {
    
}
