
package com.cs2.g3.botc_solver.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.cs2.g3.botc_solver.dto.PlayerRolesDTO;
import com.cs2.g3.botc_solver.dto.RoleAssignmentDTO;
import com.cs2.g3.botc_solver.entity.Game;
import com.cs2.g3.botc_solver.entity.Info;
import com.cs2.g3.botc_solver.repository.GameRepository;
import com.cs2.g3.botc_solver.repository.InfoRepository;
import com.cs2.g3.botc_solver.solver.GameState;
import com.cs2.g3.botc_solver.solver.Limitation;
import com.cs2.g3.botc_solver.solver.GameHandler.GameHandler;
import com.cs2.g3.botc_solver.solver.constraint_translation.InfoTranslator;

@Service
public class GamestateService {
    private final GameRepository gameRepository;
    private final InfoRepository infoRepository;

    public GamestateService(GameRepository gameRepository, InfoRepository infoRepository) {
        this.gameRepository = gameRepository;
        this.infoRepository = infoRepository;
    }

    public List<PlayerRolesDTO> calculateGamestates(String gameId) {
        int playerCount = gameRepository.findById(gameId)
            .map(Game::getPlayerCount)
            .orElse(-1);

        if (playerCount == -1) {
            throw new IllegalArgumentException("Game not found");
        }

        GameState currentState = new GameState(playerCount);
        GameHandler handler = new GameHandler(currentState);

        try {
            handler.addSetupConstraints();

            List<Info> info = infoRepository.findAllByGameId(gameId);

            for (Info i : info) {
                Limitation limitation = InfoTranslator.translateInfo(i, handler);
                if (limitation != null) {
                    handler.addLimitation(limitation);
                }
            }

            List<Map<Integer, List<String>>> assignments =
                handler.getAllValidAssignments();

            int solutionCount = assignments.size();

            if (solutionCount == 0) {
                throw new IllegalStateException("No Valid Solutions");
            }

            if (solutionCount >= 20000) {
                throw new IllegalStateException("Not Enough Info");
            }

            return summarizeAssignments(assignments);

        } finally {
            handler.close();
        }
    }

    public static List<PlayerRolesDTO> summarizeAssignments(
    	    List<Map<Integer, List<String>>> assignments
    	) {
    	    Map<Integer, Map<String, Integer>> roleCounts = new HashMap<>();

    	    for (Map<Integer, List<String>> assignment : assignments) {
    	        for (Map.Entry<Integer, List<String>> entry : assignment.entrySet()) {
    	            int player = entry.getKey();

    	            for (String role : entry.getValue()) {
    	                roleCounts
    	                    .computeIfAbsent(player, ignored -> new HashMap<>())
    	                    .merge(role, 1, Integer::sum);
    	            }
    	        }
    	    }

    	    int total = assignments.size();

    	    if (total == 0) {
    	        return List.of();
    	    }

    	    List<PlayerRolesDTO> results = new ArrayList<>();

    	    roleCounts.forEach((player, roles) -> {
    	        List<RoleAssignmentDTO> playerRoles = new ArrayList<>();

    	        roles.forEach((role, count) -> {
    	            double percentage = count * 100.0 / total;

    	            playerRoles.add(new RoleAssignmentDTO(
    	                role,
    	                count,
    	                total,
    	                percentage
    	            ));
    	        });

    	        // Sort this player's roles from most to least likely
    	        playerRoles.sort(
    	            Comparator.comparingDouble(RoleAssignmentDTO::percentage)
    	                .reversed()
    	        );

    	        results.add(new PlayerRolesDTO(player, playerRoles));
    	    });

    	    // Keep players in numerical order
    	    results.sort(Comparator.comparingInt(p -> p.player));

    	    return results;
    	}
}
