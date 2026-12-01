package com.cs2.g3.botc_solver.dto;

import java.util.Map;

import com.cs2.g3.botc_solver.enums.InfoType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class InfoDTO {
	@NotBlank(message="ID is missing")
	public String id;
	
	@Positive(message="Day is missing or invalid")
	public int day;
	
	@NotNull(message="Info type is missing or invalid")
	public InfoType type;
	
	public Map<String, Object> details;
	
	public InfoDTO(String id, int day, String type, Map<String, Object> details) {
		this.id = id;
		this.day = day;
		this.type = InfoType.fromID(type);
		this.details = details;
	}
}
