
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
	
    private ArrayList<Player> players;
    private ArrayList<Day> dayInfo;
    private ArrayList<Night> nightInfo;

    // Expected number of players.
    private final int numPlayers;

    public GameState(int numPlayers) {
        if (numPlayers < 5 || numPlayers > 15) {
            throw new IllegalArgumentException(
                    "Trouble Brewing requires 5-15 players.");
        }

        this.numPlayers = numPlayers;

        players = new ArrayList<>();
        dayInfo = new ArrayList<>();
        nightInfo = new ArrayList<>();
    }
    
    public EnumMap<RoleType, Integer> getRoleTypeCounts() {
    	EnumMap<RoleType, Integer> counts = new EnumMap<RoleType, Integer>(RoleType.class);
    	
    	int[] countsArr = roleTypeCounts[numPlayers-5];
    	for(int i = 0; i < RoleType.values().length; i++) {
    		counts.put(RoleType.values()[i], countsArr[i]);
    	}
    	return counts;
    }

    // === PLAYER MANAGEMENT ===

    public void addPlayer(Player player) {
        Objects.requireNonNull(player);

        if (getPlayer(player.getSeat()) != null) {
            throw new IllegalArgumentException(
                    "Seat " + player.getSeat() + " is already occupied.");
        }

        if (player.getSeat() > numPlayers) {
            throw new IllegalArgumentException(
                    "Seat exceeds expected player count.");
        }

        players.add(player);

        // Keep players ordered by seat.
        players.sort(Comparator.comparingInt(Player::getSeat));
    }

    public boolean removePlayer(Player player) {
        return players.remove(player);
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    // Seat numbers are 1-based.
    public Player getPlayer(int seat) {
        for (Player player : players) {
            if (player.getSeat() == seat) {
                return player;
            }
        }

        return null;
    }

    public int getNumPlayers() {
        return numPlayers;
    }

    public boolean isSetupComplete() {
        return players.size() == numPlayers;
    }

    // === DAY MANAGEMENT ===

    public void addDay(Day day) {
        dayInfo.add(Objects.requireNonNull(day));
    }

    public Day getDay(int dayNumber) {
        if (dayNumber < 1 || dayNumber > dayInfo.size()) {
            throw new IndexOutOfBoundsException(
                    "Invalid day number: " + dayNumber);
        }

        return dayInfo.get(dayNumber - 1);
    }

    public List<Day> getDayInfo() {
        return Collections.unmodifiableList(dayInfo);
    }

    // === NIGHT MANAGEMENT ===

    public void addNight(Night night) {
        nightInfo.add(Objects.requireNonNull(night));
    }

    public Night getNight(int nightNumber) {
        if (nightNumber < 1 || nightNumber > nightInfo.size()) {
            throw new IndexOutOfBoundsException(
                    "Invalid night number: " + nightNumber);
        }

        return nightInfo.get(nightNumber - 1);
    }

    public List<Night> getNightInfo() {
        return Collections.unmodifiableList(nightInfo);
    }

    // === GAME REPRESENTATION ===

    @Override
    public String toString() {

        StringBuilder sb = new StringBuilder();

        sb.append("========== GAME STATE ==========\n");

        sb.append("Players: ")
                .append(players.size())
                .append("/")
                .append(numPlayers)
                .append("\n\n");

        sb.append("========== PLAYERS ==========\n");

        for (Player player : players) {
            sb.append(player).append("\n");
        }

        sb.append("\n========== GAME HISTORY ==========\n");

        int maxRounds = Math.max(dayInfo.size(), nightInfo.size());

        for (int i = 0; i < maxRounds; i++) {

            if (i < nightInfo.size()) {
                sb.append("\nNight ").append(i + 1).append("\n");
                sb.append(nightInfo.get(i)).append("\n");
            }

            if (i < dayInfo.size()) {
                sb.append("\nDay ").append(i + 1).append("\n");
                sb.append(dayInfo.get(i)).append("\n");
            }
        }

        sb.append("\n========== END GAME STATE ==========");

        return sb.toString();
    }
}

