package com.cs2.g3.botc_solver.entity;

import java.util.LinkedHashMap;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cs2.g3.botc_solver.dto.InfoDTO;
import com.cs2.g3.botc_solver.enums.InfoType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="info")
public class Info {
	@Id
	private String id;
	
	private String gameId;
	
	@Column(name="game_day")
	private int day;
	
	private InfoType type;
	
	@JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition="json")
	private Map<String, Object> details;
	
	public Info() {}
	
	public Info(String gameId, InfoDTO info) {
		this.gameId = gameId;
		
		this.id = info.id;
		this.day = info.day;
		this.type = info.type;
		this.details = new LinkedHashMap<String, Object>(info.details);
	}
	
	public String getId() {
		return id;
	}
	
	public String getGameId() {
		return gameId;
	}
	
	public int getDay() {
		return day;
	}
	
	public InfoType getType() {
		return type;
	}
	
	public Map<String, Object> getDetails() {
		return details;
	}
}
