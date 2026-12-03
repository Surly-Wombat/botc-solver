
// === GameState ===
// Fully represents all players, claims, and public game info
// To be given to the Z3 solver

package com.cs2.g3.botc_solver.solver;

import java.util.*;

import com.cs2.g3.botc_solver.enums.RoleType;

public class GameState {

	private static int[][] roleTypeCounts = {
			{3, 0, 1, 1},
			{3, 1, 1, 1},
			{5, 0, 1, 1},
			{5, 1, 1, 1},
			{5, 2, 1, 1},
			{7, 0, 2, 1},
			{7, 1, 2, 1},
			{7, 2, 2, 1},
			{9, 0, 3, 1},
			{9, 1, 3, 1},
			{9, 2, 3, 1}
	};


    // Expected number of players.
    private final int numPlayers;

    public GameState(int numPlayers) {
        if (numPlayers < 5 || numPlayers > 15) {
            throw new IllegalArgumentException(
                    "Trouble Brewing requires 5-15 players.");
        }

        this.numPlayers = numPlayers;
    }
    
    public EnumMap<RoleType, Integer> getRoleTypeCounts() {
    	EnumMap<RoleType, Integer> counts = new EnumMap<RoleType, Integer>(RoleType.class);
    	
    	int[] countsArr = roleTypeCounts[numPlayers-5];
    	for(int i = 0; i < RoleType.values().length; i++) {
    		counts.put(RoleType.values()[i], countsArr[i]);
    	}
    	return counts;
    }

    public int getNumPlayers() {
        return numPlayers;
    }

}

