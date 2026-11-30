package com.cs2.g3.botc_solver.controller;

import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/gamestates")
public class GamestateController {
	
	@GetMapping
	// TODO: create class to return here (Object is a placeholder)
	public Object getGamestate(@CookieValue(name = "gameId") String id) {
		// TODO: calculate gamestates, send in response
		return "Yep, this endpoint exists";
	}
	
}
