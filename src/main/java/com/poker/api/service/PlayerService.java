package com.poker.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.poker.api.model.Player;
import com.poker.api.repository.PlayerRepository;

@Service
public class PlayerService {
    private final PlayerRepository repo;

    public PlayerService(PlayerRepository repo) {
        this.repo = repo;
    }

    public Player createPlayer(Player player) {
        return repo.save(player);
    }

    public List<Player> getAllPlayers() {
        return repo.findAll();
    }

    public Optional<Player> getPlayerById(Long id) {
        return repo.findById(id);
    }

    public Player updatePlayer(Long id, Player updatedPlayer) {
        Optional<Player> existingPlayer = repo.findById(id);
        if (existingPlayer.isPresent()) {
            Player player = existingPlayer.get();
            player.setName(updatedPlayer.getName());
            player.setChips(updatedPlayer.getChips());
            player.setActive(updatedPlayer.getActive());

            return repo.save(player);
        } else {
            throw new RuntimeException("Player not found with id: " + id);
        }
    }

    public void deletePlayer(Long id) {
        repo.deleteById(id);
    }
}
