package com.cs2.g3.botc_solver.service;

import java.util.ArrayList;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.cs2.g3.botc_solver.dto.InfoDTO;
import com.cs2.g3.botc_solver.entity.Game;
import com.cs2.g3.botc_solver.entity.Info;
import com.cs2.g3.botc_solver.enums.InfoType;
import com.cs2.g3.botc_solver.enums.Role;
import com.cs2.g3.botc_solver.enums.RoleType;
import com.cs2.g3.botc_solver.repository.GameRepository;
import com.cs2.g3.botc_solver.repository.InfoRepository;

@Service
public class InfoService {
	private final InfoRepository infoRepository;
	private final GameRepository gameRepository;
	
	public InfoService(InfoRepository infoRepository, GameRepository gameRepository) {
		this.infoRepository = infoRepository;
		this.gameRepository = gameRepository;
	}
	
	public String addInfo(String gameId, InfoDTO infoData) {
		try {
			int playerCount = gameRepository.findById(gameId).map(Game::getPlayerCount).orElse(-1);
			if(playerCount == -1) return "Game does not exist!";
			
			String err = validateInfo(playerCount, infoData);
			if(err != null) return err;
		} catch(Exception e) {
			return e.getMessage();
		}
		
		Info info = new Info(gameId, infoData);
		infoRepository.save(info);
		return null;
	}
	
	@SuppressWarnings("unchecked")
	private String validateInfo(int playerCount, InfoDTO infoData) {
		if(infoData.type == InfoType.OWN_ROLE) {
			String err = containsFields(infoData.details, "role");
			if(err != null) return err;
			
			Role role = Role.fromID((String) infoData.details.get("role"));
			if(role == null) return "Invalid role specified";
			
			if(role.getType() == RoleType.MINION || role == Role.IMP) return "Solver is only intended for use by Good players";
			if(role == Role.DRUNK) return "You cannot be told you are the Drunk";
		} else if(infoData.type == InfoType.ROLE_INFO) {
			String err = containsFields(infoData.details, "role", "info");
			if(err != null) return err;
			
			Role role = Role.fromID((String) infoData.details.get("role"));
			if(role == null) return "Invalid role specified";
			
			String infoErr = validateRoleInfo(playerCount, 0, role, (Map<String, Object>) infoData.details.get("info"));
			if(infoErr != null) return infoErr;
		} else if(infoData.type == InfoType.EXECUTION) {
			String err = containsFields(infoData.details, "player");
			if(err != null) return err;
			
			int player = Integer.parseInt((String) infoData.details.get("player"));
			if(player < 0 || player >= playerCount) return "Invalid player specified";
		} else if(infoData.type == InfoType.DEATH) {
			String err = containsFields(infoData.details, "player");
			if(err != null) return err;
			
			int player = Integer.parseInt((String) infoData.details.get("player"));
			if(player < 0 || player >= playerCount) return "Invalid player specified";
		} else if(infoData.type == InfoType.VIRGIN_DEATH || infoData.type == InfoType.VIRGIN_SURVIVAL) {
			String err = containsFields(infoData.details, "virgin", "nominator");
			if(err != null) return err;
			
			int virgin = Integer.parseInt((String) infoData.details.get("virgin"));
			int nominator = Integer.parseInt((String) infoData.details.get("nominator"));
			if(virgin < 0 || nominator < 0 || virgin >= playerCount || nominator >= playerCount) return "Invalid player specified";
			if(virgin == nominator) return "Virgin and nominator cannot be the same player";
		} else if(infoData.type == InfoType.SLAYER) {
			String err = containsFields(infoData.details, "slayer", "target", "died");
			if(err != null) return err;
			
			int slayer = Integer.parseInt((String) infoData.details.get("slayer"));
			int target = Integer.parseInt((String) infoData.details.get("target"));
			if(slayer < 0 || target < 0 || slayer >= playerCount || target >= playerCount) return "Invalid player specified";
			if(slayer == target) return "Slayer and target cannot be the same player";
			
			boolean died = (boolean) infoData.details.get("died"); // Dummy: will throw error if died is not bool
		} else if(infoData.type == InfoType.SINGLE_CLAIM) {
			String err = containsFields(infoData.details, "player", "role");
			if(err != null) return err;
			
			int player = Integer.parseInt((String) infoData.details.get("player"));
			if(player < 0 || player >= playerCount) return "Invalid player specified";
			if(player == 0) return "Use Own Role instead of Role Claim for yourself";
			
			Role role = Role.fromID((String) infoData.details.get("role"));
			if(role == null) return "Invalid role specified";
		} else if(infoData.type == InfoType.MULTIPLE_CLAIM) {
			String err = containsFields(infoData.details, "player", "roles");
			if(err != null) return err;
			
			int player = Integer.parseInt((String) infoData.details.get("player"));
			if(player < 0 || player >= playerCount) return "Invalid player specified";
			if(player == 0) return "Use Own Role instead of Role Claim for yourself";
			
			ArrayList<Object> roleIds = (ArrayList<Object>) infoData.details.get("roles");
			for(Object roleId : roleIds) {
				if(Role.fromID((String) roleId) == null) return "Invalid role specified";
			}
		} else if(infoData.type == InfoType.INFO_CLAIM) {
			String err = containsFields(infoData.details, "claimer", "role", "info");
			if(err != null) return err;
			
			int claimer = Integer.parseInt((String) infoData.details.get("claimer"));
			if(claimer < 0 || claimer >= playerCount) return "Invalid player specified";
			if(claimer == 0) return "Use Nighttime Role Info instead of Info Claim for yourself";
			
			Role role = Role.fromID((String) infoData.details.get("role"));
			if(role == null) return "Invalid role specified";
			
			String infoErr = validateRoleInfo(playerCount, 0, role, (Map<String, Object>) infoData.details.get("info"));
			if(infoErr != null) return infoErr;
		} else if(infoData.type == InfoType.SOCIAL_READ) {
			String err = containsFields(infoData.details, "player", "trust");
			if(err != null) return err;
			
			int player = Integer.parseInt((String) infoData.details.get("player"));
			if(player < 0 || player >= playerCount) return "Invalid player specified";
			if(player == 0) return "You can't do a social read on yourself";
			
			boolean died = (boolean) infoData.details.get("trust"); // Dummy: will throw error if trust is not bool
		}
		
		return null;
	}
	
	private String containsFields(Map<String, Object> map, String... keys) {
		for(String k : keys) {
			if(!map.containsKey(k) || map.get(k) == null) return "Field '" + k + "' is not specified";
		}
		return null;
	}
	
	private String validateRoleInfo(int playerCount, int informant, Role role, Map<String, Object> info) {
		if(role == Role.WASHERWOMAN) {
			String err = containsFields(info, "player1", "player2", "role");
			if(err != null) return err;
			
			int player1 = Integer.parseInt((String) info.get("player1"));
			int player2 = Integer.parseInt((String) info.get("player2"));
			if(player1 < 0 || player2 < 0 || player1 >= playerCount || player2 >= playerCount) return "Invalid player specified";
			if(player1 == informant || player2 == informant) return "Washerwoman cannot be shown themself";
			if(player1 == player2) return "Player 1 and Player 2 cannot be the same player";
			
			Role seenRole = Role.fromID((String) info.get("role"));
			if(seenRole == null) return "Invalid role specified";
			if(seenRole.getType() != RoleType.TOWNSFOLK) return "Washerwoman must be shown Townsfolk";
		} else if(role == Role.LIBRARIAN) {
			String err = containsFields(info, "player1", "player2", "role", "none");
			if(err != null) return err;
			
			if((boolean) info.get("none")) return null;
			
			int player1 = Integer.parseInt((String) info.get("player1"));
			int player2 = Integer.parseInt((String) info.get("player2"));
			if(player1 < 0 || player2 < 0 || player1 >= playerCount || player2 >= playerCount) return "Invalid player specified";
			if(player1 == informant || player2 == informant) return "Librarian cannot be shown themself";
			if(player1 == player2) return "Player 1 and Player 2 cannot be the same player";
			
			Role seenRole = Role.fromID((String) info.get("role"));
			if(seenRole == null) return "Invalid role specified";
			if(seenRole.getType() != RoleType.OUTSIDER) return "Librarian must be shown Outsider";
		} else if(role == Role.INVESTIGATOR) {
			String err = containsFields(info, "player1", "player2", "role");
			if(err != null) return err;
			
			int player1 = Integer.parseInt((String) info.get("player1"));
			int player2 = Integer.parseInt((String) info.get("player2"));
			if(player1 < 0 || player2 < 0 || player1 >= playerCount || player2 >= playerCount) return "Invalid player specified";
			if(player1 == informant || player2 == informant) return "Investigator cannot be shown themself";
			if(player1 == player2) return "Player 1 and Player 2 cannot be the same player";
			
			Role seenRole = Role.fromID((String) info.get("role"));
			if(seenRole == null) return "Invalid role specified";
			if(seenRole.getType() != RoleType.MINION) return "Investigator must be shown Minion";
		} else if(role == Role.CHEF) {
			String err = containsFields(info, "pairs");
			if(err != null) return err;
			
			int pairs = Integer.parseInt((String) info.get("pairs"));
			if(pairs < 0 || pairs > 3) return "There must be between 0 and 3 pairs";
		} else if(role == Role.EMPATH) {
			String err = containsFields(info, "neighbors");
			if(err != null) return err;
			
			int neighbors = Integer.parseInt((String) info.get("neighbors"));
			if(neighbors < 0 || neighbors > 2) return "There must be between 0 and 2 Evil neighbors";
		} else if(role == Role.FORTUNE_TELLER) {
			String err = containsFields(info, "player1", "player2", "demon");
			if(err != null) return err;
			
			int player1 = Integer.parseInt((String) info.get("player1"));
			int player2 = Integer.parseInt((String) info.get("player2"));
			if(player1 < 0 || player2 < 0 || player1 >= playerCount || player2 >= playerCount) return "Invalid player specified";
			if(player1 == informant || player2 == informant) return "Fortune Teller cannot choose themself";
			if(player1 == player2) return "Player 1 and Player 2 cannot be the same player";
			
			boolean demon = (boolean) info.get("demon"); // Dummy to make sure demon is bool
		} else if(role == Role.UNDERTAKER) {
			String err = containsFields(info, "player", "role");
			if(err != null) return err;
			
			int player = Integer.parseInt((String) info.get("player"));
			if(player < 0 || player >= playerCount) return "Invalid player specified";
			if(player == informant) return "Undertaker cannot be shown themself";
			
			Role seenRole = Role.fromID((String) info.get("role"));
			if(seenRole == null) return "Invalid role specified";
		} else if(role == Role.RAVENKEEPER) {
			String err = containsFields(info, "player", "role");
			if(err != null) return err;
			
			int player = Integer.parseInt((String) info.get("player"));
			if(player < 0 || player >= playerCount) return "Invalid player specified";
			if(player == informant) return "Ravenkeeper cannot be shown themself";
			
			Role seenRole = Role.fromID((String) info.get("role"));
			if(seenRole == null) return "Invalid role specified";
		} else {
			return "This role does not get information";
		}
		
		return null;
	}
	
	public void deleteInfo(String id) {
		infoRepository.deleteById(id);
	}
}
