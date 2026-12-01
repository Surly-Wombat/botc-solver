package com.cs2.g3.botc_solver.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="games")
public class Game {
	@Id
	private String id;
	
	private int playerCount;
	
	public Game() {}
	
	public Game(String id, int playerCount) {
		this.id = id;
		this.playerCount = playerCount;
	}
	
	public String getId() {
		return id;
	}
	
	public int getPlayerCount() {
		return playerCount;
	}
}
