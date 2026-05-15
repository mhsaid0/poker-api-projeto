package com.poker.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.poker.api.dto.GameDTO;
import com.poker.api.model.Game;
import com.poker.api.model.PlayerGame;
import com.poker.api.model.enums.PlayerAction;
import com.poker.api.service.GameService;
import com.poker.api.service.WinnerService;

@RestController 
@RequestMapping("/game") 
public class GameController {
    
    private final GameService service;
    private final WinnerService winnerService;

    public GameController(GameService service, WinnerService winnerService){
        this.service = service;
        this.winnerService = winnerService;
    }

    @PostMapping("/start")
    public ResponseEntity<GameDTO> startGame(){
        return ResponseEntity.ok(new GameDTO(service.startGame()));
    }

    @PostMapping("/{gameId}/players/{playerId}")
    public ResponseEntity<GameDTO> addPlayerToGame(@PathVariable Long gameId, @PathVariable Long playerId){
        return ResponseEntity.ok(new GameDTO(service.addPlayerToGame(gameId, playerId)));
    }

    @PostMapping("/{gameId}/deal")
    public ResponseEntity<GameDTO> dealCards(@PathVariable Long gameId){
        return ResponseEntity.ok(new GameDTO(service.dealCards(gameId)));
    }

    @PostMapping("/{gameId}/next")
    public ResponseEntity<GameDTO> nextPhase(@PathVariable Long gameId){
        return ResponseEntity.ok(new GameDTO(service.nextPhase(gameId)));
    }

    @PostMapping("/{gameId}/action")
    public ResponseEntity<GameDTO> playerAction(@PathVariable Long gameId, @RequestParam Long playerId,
        @RequestParam PlayerAction action, @RequestParam(defaultValue = "0") int amount){
            return ResponseEntity.ok(new GameDTO(service.playerAction(gameId, playerId, action, amount)));
        }

    @GetMapping("/{gameId}/winner")
    public ResponseEntity<List<PlayerGame>> getWinners(@PathVariable Long gameId){
        Game game = service.getGame(gameId);
        return ResponseEntity.ok(winnerService.determineWinners(game));
    }

    @GetMapping("/{gameId}")
    public ResponseEntity<GameDTO> getGame(@PathVariable Long gameId){
        return ResponseEntity.ok(new GameDTO(service.getGame(gameId)));
    }
}
