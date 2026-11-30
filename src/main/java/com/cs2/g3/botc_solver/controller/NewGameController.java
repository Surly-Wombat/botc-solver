package com.cs2.g3.botc_solver.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/new-game")
public class NewGameController {

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public void createNewGame(@CookieValue(name = "gameId") String id, @Valid @RequestBody NewGameRequest data) {
		// TODO: add new game to database
	}
	
}

record NewGameRequest(@Size(min = 5, max = 13, message="Player count is missing or invalid") int playerCount) {}