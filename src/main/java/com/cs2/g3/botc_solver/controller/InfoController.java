package com.cs2.g3.botc_solver.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.cs2.g3.botc_solver.dto.Info;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/info")
public class InfoController {

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public void createNewInfo(@CookieValue(name = "gameId") String id, @Valid @RequestBody Info info) {
		// TODO: add new info to database
	}
	
	@DeleteMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteInfo(@CookieValue(name = "gameId") String id, @Valid @RequestBody InfoDeleteRequest data) {
		// TODO: delete info from database
	}
	
}

record InfoDeleteRequest(String id) {}