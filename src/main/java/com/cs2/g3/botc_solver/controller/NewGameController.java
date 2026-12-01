package com.cs2.g3.botc_solver.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.cs2.g3.botc_solver.service.GameService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@RestController
@RequestMapping("/new-game")
public class NewGameController {

	private final GameService gameService;
	
	public NewGameController(GameService gameService) {
		this.gameService = gameService;
	}
	
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public void createNewGame(@CookieValue(name = "gameId") String id, @Valid @RequestBody NewGameRequest data) {
		gameService.createGame(id, data.playerCount());
	}
	
}

record NewGameRequest(@Min(value=5, message="Player count is missing or invalid") @Max(value=13, message="Player count is missing or invalid") int playerCount) {}