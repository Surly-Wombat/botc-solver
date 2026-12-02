package com.cs2.g3.botc_solver.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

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
	private static final Logger log = LoggerFactory.getLogger(GamestateService.class);
	
	private record RoleAssignmentStat(
		    int player,
		    String role,
		    int count,
		    int total,
		    double percentage
		) {}
	
	public GamestateService(GameRepository gameRepository, InfoRepository infoRepository) {
		this.gameRepository = gameRepository;
		this.infoRepository = infoRepository;
	}
	
	public void calculateGamestates(String gameId) {
		int playerCount = gameRepository.findById(gameId).map(Game::getPlayerCount).orElse(-1);
		if(playerCount == -1) return;
		
		GameState currentState = new GameState(playerCount);
		GameHandler handler = new GameHandler(currentState);
		handler.addSetupConstraints();
		
		List<Info> info = infoRepository.findAllByGameId(gameId);
		for(Info i : info) {
			Limitation limitation = InfoTranslator.translateInfo(i, handler);
			if(limitation != null) handler.addLimitation(limitation);
		}
		
		long start = System.currentTimeMillis();

		List<Map<Integer, List<String>>> assignments = handler.getAllValidAssignments();

		List<RoleAssignmentStat> summary = summarizeAssignments(assignments);
		// TODO: actually send something back to the client
			summary.forEach(stat -> log.info(
					String.format(
					        "Player %d was the %s %.1f%% of the time (%d/%d)",
					        stat.player(),
					        stat.role(),
					        stat.percentage(),
					        stat.count(),
					        stat.total()
					    )
			));
		
		log.info("Generated all states in {}ms", System.currentTimeMillis() - start);
		
		handler.close();
	}
	
	public static List<RoleAssignmentStat> summarizeAssignments(
	        List<Map<Integer, List<String>>> assignments) {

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

	    List<RoleAssignmentStat> results = new ArrayList<>();

	    roleCounts.forEach((player, roles) -> {
	        roles.forEach((role, count) -> {
	            double percentage = count * 100.0 / total;

	            results.add(new RoleAssignmentStat(
	                player,
	                role,
	                count,
	                total,
	                percentage
	            ));
	        });
	    });

	    results.sort(
	        Comparator.comparingDouble(RoleAssignmentStat::percentage)
	            .reversed()
	    );

	    return results;
	}
}
