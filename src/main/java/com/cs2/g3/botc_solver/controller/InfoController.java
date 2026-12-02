package com.cs2.g3.botc_solver.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.cs2.g3.botc_solver.dto.InfoDTO;
import com.cs2.g3.botc_solver.service.InfoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/info")
public class InfoController {

	private final InfoService infoService;
	
	private static final Logger log = LoggerFactory.getLogger(InfoController.class);
	
	public InfoController(InfoService infoService) {
		this.infoService = infoService;
	}
	
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public void createNewInfo(@CookieValue(name = "gameId") String id, @Valid @RequestBody InfoDTO info) {
		String err = infoService.addInfo(id, info);
		if(err != null) {
			log.error(err);
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, err);
		}
	}
	
	@DeleteMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteInfo(@CookieValue(name = "gameId") String id, @Valid @RequestBody InfoDeleteRequest data) {
		infoService.deleteInfo(data.id());
	}
	
}

record InfoDeleteRequest(String id) {}