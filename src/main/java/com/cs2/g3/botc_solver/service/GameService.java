package com.cs2.g3.botc_solver.service;

import org.springframework.stereotype.Service;

import com.cs2.g3.botc_solver.entity.Game;
import com.cs2.g3.botc_solver.repository.GameRepository;

@Service
public class GameService {
	private final GameRepository gameRepository;
	
	public GameService(GameRepository gameRepository) {
		this.gameRepository = gameRepository;
	}
	
	public void createGame(String gameId, int playerCount) {
		Game game = new Game(gameId, playerCount);
		gameRepository.save(game);
	}
}
