package com.cs2.g3.botc_solver.controller;

import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cs2.g3.botc_solver.service.GamestateService;

@RestController
@RequestMapping("/gamestates")
public class GamestateController {
	
	private final GamestateService gamestateService;
	
	public GamestateController(GamestateService gamestateService) {
		this.gamestateService = gamestateService;
	}
	
	@GetMapping
	// TODO: create DTO class to return here (Object is a placeholder)
	public Object getGamestate(@CookieValue(name = "gameId") String id) {
		// TODO: actually respond with a gamestate
		gamestateService.calculateGamestates(id);
		return "Yep, this endpoint exists";
	}
	
}
