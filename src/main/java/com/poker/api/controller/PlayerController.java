package com.poker.api.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.poker.api.model.Player;
import com.poker.api.service.PlayerService;

@RestController
@RequestMapping("/players")
public class PlayerController {
    
    private final PlayerService service;

    public PlayerController(PlayerService service) {
        this.service = service;
    }  

    @PostMapping
    public ResponseEntity<Player> createPlayer(@RequestBody Player player){
        Player created = service.createPlayer(player);
        return ResponseEntity.ok(created);
    }

    @GetMapping
    public ResponseEntity<List<Player>> getAllPlayers(){
        return ResponseEntity.ok(service.getAllPlayers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Player> getPlayerById(@PathVariable Long id){
        Optional<Player> player = service.getPlayerById(id);
        
        return player.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Player> updatePlayer( @PathVariable Long id, @RequestBody Player player) {
        try {
            Player updated = service.updatePlayer(id, player);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e){
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlayer(@PathVariable Long id){
        service.deletePlayer(id);
        return ResponseEntity.noContent().build();
    }
}
