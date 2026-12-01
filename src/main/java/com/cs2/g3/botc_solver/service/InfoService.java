package com.cs2.g3.botc_solver.service;

import org.springframework.stereotype.Service;

import com.cs2.g3.botc_solver.dto.InfoDTO;
import com.cs2.g3.botc_solver.entity.Info;
import com.cs2.g3.botc_solver.repository.InfoRepository;

@Service
public class InfoService {
	private final InfoRepository infoRepository;
	
	public InfoService(InfoRepository infoRepository) {
		this.infoRepository = infoRepository;
	}
	
	public void addInfo(String gameId, InfoDTO infoData) {
		// TODO: check if data is sensical before adding to repository
		Info info = new Info(gameId, infoData);
		infoRepository.save(info);
	}
	
	public void deleteInfo(String id) {
		infoRepository.deleteById(id);
	}
}
