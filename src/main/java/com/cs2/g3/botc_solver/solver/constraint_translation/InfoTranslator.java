package com.cs2.g3.botc_solver.solver.constraint_translation;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import com.cs2.g3.botc_solver.entity.Info;
import com.cs2.g3.botc_solver.enums.InfoType;
import com.cs2.g3.botc_solver.enums.Role;
import com.cs2.g3.botc_solver.enums.RoleType;
import com.cs2.g3.botc_solver.solver.Limitation;
import com.cs2.g3.botc_solver.solver.GameHandler.GameHandler;

public class InfoTranslator {
	private static Role[] NON_TOWNSFOLK = {
			Role.BUTLER,
			Role.DRUNK,
			Role.SAINT,
			Role.RECLUSE,
			Role.BARON,
			Role.SCARLET_WOMAN,
			Role.POISONER,
			Role.SPY,
			Role.IMP
	};
	
	private static Role[] EVIL = {
			Role.BARON,
			Role.SCARLET_WOMAN,
			Role.POISONER,
			Role.SPY,
			Role.IMP
	};
	
	public static Limitation translateInfo(Info info, GameHandler handler) {
		InfoType type = info.getType();
		if(type == InfoType.OWN_ROLE) { // player is role OR player is drunk
			Role role = Role.fromID((String) info.getDetails().get("role"));
			PlayerRoleConstraint constraint = new PlayerRoleConstraint(0, role, Role.DRUNK);
			return constraint.getLimitation(handler);
		} else if(type == InfoType.ROLE_INFO) {
			Role role = Role.fromID((String) info.getDetails().get("role"));
			Map<String, Object> roleInfo = (Map<String, Object>) info.getDetails().get("info");
			
			Limitation infoLimitation = getRoleInfoLimitation(0, role, roleInfo, handler);
			if(infoLimitation == null) return null;
			PlayerRoleConstraint drunk = new PlayerRoleConstraint(0, Role.DRUNK);
			return Limitation.any(infoLimitation, drunk.getLimitation(handler));
		} else if(type == InfoType.EXECUTION) { // player was not saint AND (player was not demon OR scarlet woman exists)
			int player = Integer.parseInt((String) info.getDetails().get("player"));
			
			PlayerNotRoleConstraint notDemon = new PlayerNotRoleConstraint(player, Role.IMP);
			RoleExistsConstraint scarletWoman = new RoleExistsConstraint(Role.SCARLET_WOMAN);
			
			Limitation notSaint = (new PlayerNotRoleConstraint(player, Role.SAINT)).getLimitation(handler);
			return Limitation.all(notSaint, Limitation.any(notDemon.getLimitation(handler), scarletWoman.getLimitation(handler)));
		} else if(type == InfoType.DEATH) {
			return null;
		} else if(type == InfoType.NO_DEATH) { // soldier exists OR monk exists
			RoleExistsConstraint soldierExists = new RoleExistsConstraint(Role.SOLDIER);
			RoleExistsConstraint monkExists = new RoleExistsConstraint(Role.MONK);
			return Limitation.any(soldierExists.getLimitation(handler), monkExists.getLimitation(handler));
		} else if(type == InfoType.VIRGIN_DEATH) { // virgin is virgin AND (nominator is townsfolk OR nominator is spy)
			int virgin = Integer.parseInt((String) info.getDetails().get("virgin"));
			int nominator = Integer.parseInt((String) info.getDetails().get("nominator"));
			
			PlayerRoleConstraint wasVirgin = new PlayerRoleConstraint(virgin, Role.VIRGIN);
			PlayerNotRoleConstraint townsfolk = new PlayerNotRoleConstraint(nominator, NON_TOWNSFOLK);
			PlayerRoleConstraint spy = new PlayerRoleConstraint(nominator, Role.SPY);
			
			Limitation townsfolkOrSpy = Limitation.any(townsfolk.getLimitation(handler), spy.getLimitation(handler));
			return Limitation.all(wasVirgin.getLimitation(handler), townsfolkOrSpy);
		} else if(type == InfoType.VIRGIN_SURVIVAL) { // virgin is not virgin OR nominator is not townsfolk
			int virgin = Integer.parseInt((String) info.getDetails().get("virgin"));
			int nominator = Integer.parseInt((String) info.getDetails().get("nominator"));
			
			PlayerNotRoleConstraint notVirgin = new PlayerNotRoleConstraint(virgin, Role.VIRGIN);
			PlayerRoleConstraint notTownsfolk = new PlayerRoleConstraint(nominator, NON_TOWNSFOLK);
			return Limitation.any(notVirgin.getLimitation(handler), notTownsfolk.getLimitation(handler));
		} else if(type == InfoType.SLAYER) {
			int slayer = Integer.parseInt((String) info.getDetails().get("slayer"));
			int target = Integer.parseInt((String) info.getDetails().get("target"));
			boolean died = (boolean) info.getDetails().get("died");
			
			if(died) { // target is recluse OR (target is imp AND scarlet woman exists)
				PlayerRoleConstraint wasRecluse = new PlayerRoleConstraint(target, Role.RECLUSE);
				
				PlayerRoleConstraint wasImp = new PlayerRoleConstraint(target, Role.IMP);
				RoleExistsConstraint scarletWoman = new RoleExistsConstraint(Role.SCARLET_WOMAN);
				
				Limitation transferred = Limitation.all(wasImp.getLimitation(handler), scarletWoman.getLimitation(handler));
				
				Limitation isSlayer = (new PlayerRoleConstraint(slayer, Role.SLAYER)).getLimitation(handler);
				return Limitation.all(isSlayer, Limitation.any(wasRecluse.getLimitation(handler), transferred));
			} else { // slayer is not slayer OR target is not demon
				PlayerNotRoleConstraint notSlayer = new PlayerNotRoleConstraint(slayer, Role.SLAYER);
				PlayerNotRoleConstraint notDemon = new PlayerNotRoleConstraint(target, Role.IMP);
				return Limitation.any(notSlayer.getLimitation(handler), notDemon.getLimitation(handler));
			}
		} else if(type == InfoType.SINGLE_CLAIM) { // claimer is role OR claimer is drunk OR claimer is evil
			int player = Integer.parseInt((String) info.getDetails().get("player"));
			Role role = Role.fromID((String) info.getDetails().get("role"));
			
			List<Role> possibleRoles = addEvilsAndDrunk(role);
			PlayerRoleConstraint constraint = new PlayerRoleConstraint(player, possibleRoles);
			return constraint.getLimitation(handler);
		} else if(type == InfoType.MULTIPLE_CLAIM) { // claimer is one of roles OR claimer is drunk OR claimer is evil
			int player = Integer.parseInt((String) info.getDetails().get("player"));
			List<Role> roles = ((List<String>) info.getDetails().get("roles")).stream().map(Role::fromID).toList();
			
			roles = addEvilsAndDrunk(roles);
			PlayerRoleConstraint constraint = new PlayerRoleConstraint(player, roles);
			return constraint.getLimitation(handler);
		} else if(type == InfoType.INFO_CLAIM) {
			int player = Integer.parseInt((String) info.getDetails().get("claimer"));
			Role role = Role.fromID((String) info.getDetails().get("role"));
			Map<String, Object> roleInfo = (Map<String, Object>) info.getDetails().get("info");
			
			Limitation infoLimitation = getRoleInfoLimitation(player, role, roleInfo, handler);
			if(infoLimitation == null) return null;
			PlayerRoleConstraint isEvil = new PlayerRoleConstraint(player, EVIL);
			PlayerRoleConstraint isDrunk = new PlayerRoleConstraint(player, Role.DRUNK);

			return Limitation.any(infoLimitation, isEvil.getLimitation(handler), isDrunk.getLimitation(handler));
		} else if(type == InfoType.SOCIAL_READ) {
			int player = Integer.parseInt((String) info.getDetails().get("player"));
			boolean trust = (boolean) info.getDetails().get("trust");
			
			if(trust) { // player is not evil
				PlayerNotRoleConstraint constraint = new PlayerNotRoleConstraint(player, EVIL);
				return constraint.getLimitation(handler);
			} else { // player is evil
				PlayerRoleConstraint constraint = new PlayerRoleConstraint(player, EVIL);
				return constraint.getLimitation(handler);
			}
		} else {
			return null;
		}
	}
	
	private static Limitation getRoleInfoLimitation(int source, Role role, Map<String, Object> info, GameHandler handler) {
		if(role == Role.WASHERWOMAN) {
			int player1 = Integer.parseInt((String) info.get("player1"));
			int player2 = Integer.parseInt((String) info.get("player2"));
			Role seenRole = Role.fromID((String) info.get("role"));
			
			PlayerRoleConstraint p1 = new PlayerRoleConstraint(player1, seenRole, Role.SPY);
			PlayerRoleConstraint p2 = new PlayerRoleConstraint(player2, seenRole, Role.SPY);
			return Limitation.any(p1.getLimitation(handler), p2.getLimitation(handler));
		} else if(role == Role.LIBRARIAN) {
			boolean none = (boolean) info.get("none");
			if(none) return null;
			
			int player1 = Integer.parseInt((String) info.get("player1"));
			int player2 = Integer.parseInt((String) info.get("player2"));
			Role seenRole = Role.fromID((String) info.get("role"));
			
			PlayerRoleConstraint p1 = new PlayerRoleConstraint(player1, seenRole, Role.SPY);
			PlayerRoleConstraint p2 = new PlayerRoleConstraint(player2, seenRole, Role.SPY);
			return Limitation.any(p1.getLimitation(handler), p2.getLimitation(handler));
		} else if(role == Role.INVESTIGATOR) {
			int player1 = Integer.parseInt((String) info.get("player1"));
			int player2 = Integer.parseInt((String) info.get("player2"));
			Role seenRole = Role.fromID((String) info.get("role"));
			
			PlayerRoleConstraint p1 = new PlayerRoleConstraint(player1, seenRole, Role.RECLUSE);
			PlayerRoleConstraint p2 = new PlayerRoleConstraint(player2, seenRole, Role.RECLUSE);
			return Limitation.any(p1.getLimitation(handler), p2.getLimitation(handler));
		} else if(role == Role.CHEF) {
		    int neighbors = Integer.parseInt((String) info.get("pairs"));

		    int playerCount = handler.getGameState().getNumPlayers();

		    List<Limitation> adjacentPairs = new java.util.ArrayList<>();

		    for(int i = 0; i < playerCount; i++) {
		        int player1 = i;
		        int player2 = (i + 1) % playerCount;

		        PlayerRoleConstraint p1Evil = new PlayerRoleConstraint(player1, EVIL);
		        PlayerRoleConstraint p1Recluse = new PlayerRoleConstraint(player1, Role.RECLUSE);
		        Limitation p1 = Limitation.any(p1Evil.getLimitation(handler), p1Recluse.getLimitation(handler));
		        
		        PlayerRoleConstraint p2Evil = new PlayerRoleConstraint(player2, EVIL);
		        PlayerRoleConstraint p2Recluse = new PlayerRoleConstraint(player2, Role.RECLUSE);
		        Limitation p2 = Limitation.any(p2Evil.getLimitation(handler), p2Recluse.getLimitation(handler));

		        adjacentPairs.add(Limitation.all(p1, p2));
		    }

		    Limitation noSpy = Limitation.exactly(neighbors, adjacentPairs);
		    Limitation spyExists = (new RoleExistsConstraint(Role.SPY)).getLimitation(handler);
		    Limitation withSpy = Limitation.exactly(neighbors + 1, adjacentPairs);
		    return Limitation.any(noSpy, Limitation.all(spyExists, withSpy));
		} else if(role == Role.EMPATH) {
			int player1 = Integer.parseInt((String) info.get("player1"));
			int player2 = Integer.parseInt((String) info.get("player2"));
			int neighbors = Integer.parseInt((String) info.get("neighbors"));
			
			if(neighbors == 0) {
				PlayerNotRoleConstraint p1Good = new PlayerNotRoleConstraint(player1, EVIL);
				PlayerRoleConstraint p1Spy = new PlayerRoleConstraint(player1, Role.SPY);
				Limitation p1 = Limitation.any(p1Good.getLimitation(handler), p1Spy.getLimitation(handler));
				
				PlayerNotRoleConstraint p2Good = new PlayerNotRoleConstraint(player2, EVIL);
				PlayerRoleConstraint p2Spy = new PlayerRoleConstraint(player2, Role.SPY);
				Limitation p2 = Limitation.any(p2Good.getLimitation(handler), p2Spy.getLimitation(handler));
				
				return Limitation.all(p1, p2);
			} else {
				PlayerRoleConstraint p1Evil = new PlayerRoleConstraint(player1, EVIL);
				PlayerRoleConstraint p1Recluse = new PlayerRoleConstraint(player1, Role.RECLUSE);
				Limitation p1 = Limitation.any(p1Evil.getLimitation(handler), p1Recluse.getLimitation(handler));
				
				PlayerRoleConstraint p2Evil = new PlayerRoleConstraint(player2, EVIL);
				PlayerRoleConstraint p2Recluse = new PlayerRoleConstraint(player2, Role.RECLUSE);
				Limitation p2 = Limitation.any(p2Evil.getLimitation(handler), p2Recluse.getLimitation(handler));
				
				if(neighbors == 1) return Limitation.exactlyOne(p1, p2);
				else return Limitation.all(p1, p2);
			}
		} else if(role == Role.FORTUNE_TELLER) {
			int player1 = Integer.parseInt((String) info.get("player1"));
			int player2 = Integer.parseInt((String) info.get("player2"));
			boolean demon = (boolean) info.get("demon");
			
			if(demon) {
				Limitation p1 = (new PlayerRegistersDemonConstraint(player1)).getLimitation(handler);
				Limitation p2 = (new PlayerRegistersDemonConstraint(player2)).getLimitation(handler);
				return Limitation.any(p1, p2);
			} else {
				Limitation p1 = (new PlayerNotRegistersDemonConstraint(player1)).getLimitation(handler);
				Limitation p2 = (new PlayerNotRegistersDemonConstraint(player2)).getLimitation(handler);
				return Limitation.all(p1, p2);
			}
		} else if(role == Role.UNDERTAKER || role == Role.RAVENKEEPER) {
			int player = Integer.parseInt((String) info.get("player"));
			Role seenRole = Role.fromID((String) info.get("role"));
			
			PlayerRoleConstraint isRole = new PlayerRoleConstraint(player, seenRole);
			Role misregisterRole = (seenRole.getType() == RoleType.TOWNSFOLK || seenRole.getType() == RoleType.OUTSIDER) ? Role.SPY : Role.RECLUSE;
			PlayerRoleConstraint misregister = new PlayerRoleConstraint(player, misregisterRole);
			return Limitation.any(isRole.getLimitation(handler), misregister.getLimitation(handler));
		} else {
			return null;
		}
	}
	
	private static List<Role> addEvilsAndDrunk(Role... roles) {
		return addEvilsAndDrunk(List.of(roles));
	}
	
	private static List<Role> addEvilsAndDrunk(List<Role> roles) {
	    List<Role> rolesList = Stream.concat(
	        Stream.of(
	            Role.IMP,
	            Role.POISONER,
	            Role.BARON,
	            Role.SPY,
	            Role.SCARLET_WOMAN,
	            Role.DRUNK
	        ),
	        roles.stream()
	    ).distinct().toList();

	    return rolesList;
	}
}
