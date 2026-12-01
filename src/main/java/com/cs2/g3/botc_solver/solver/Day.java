
// === Day ===
//This class stores public information associated with a particular day.

package com.cs2.g3.botc_solver.solver;

import java.util.*;

public class Day {

    // === NOMINATION ===

    public static class Nomination {

        private final Player nominator;
        private final Player nominee;

        // Maps each voter to their vote.
        private final LinkedHashMap<Player, Boolean> votes;

        private Nomination(Player nominator, Player nominee) {
            this.nominator = Objects.requireNonNull(nominator);
            this.nominee = Objects.requireNonNull(nominee);
            this.votes = new LinkedHashMap<>();
        }

        public Player getNominator() {
            return nominator;
        }

        public Player getNominee() {
            return nominee;
        }

        public Map<Player, Boolean> getVotes() {
            return Collections.unmodifiableMap(votes);
        }

        public void recordVote(Player voter, boolean votedYes) {
            votes.put(Objects.requireNonNull(voter), votedYes);
        }

        @Override
        public String toString() {
            return nominator.getSeat() + " nominated "
                    + nominee.getSeat() + " | Votes: " + votes;
        }
    }

    // === DAY INFORMATION ===

    private ArrayList<Nomination> nominations;

    // Player executed during this day, if any.
    private Player execution;

    // All publicly known deaths during this day.
    private ArrayList<Player> deaths;

    // Other public announcements.
    private ArrayList<String> announcements;

    public Day() {
        nominations = new ArrayList<>();
        deaths = new ArrayList<>();
        announcements = new ArrayList<>();
        execution = null;
    }

    // === NOMINATIONS ===

    public void addNomination(Player nominator, Player nominee) {
        nominations.add(new Nomination(nominator, nominee));
    }

    public void recordVote(
            int nominationIndex, Player voter, boolean votedYes) {

        nominations.get(nominationIndex)
                .recordVote(voter, votedYes);
    }

    public List<Nomination> getNominations() {
        return Collections.unmodifiableList(nominations);
    }

    // === EXECUTION ===

    public void setExecution(Player player) {
        execution = player;

        if (player != null) {
            recordDeath(player);
        }
    }

    public Player getExecution() {
        return execution;
    }

    // === DEATHS ===

    public void recordDeath(Player player) {
        if (!deaths.contains(player)) {
            deaths.add(player);
        }
    }

    public List<Player> getDeaths() {
        return Collections.unmodifiableList(deaths);
    }

    // === ANNOUNCEMENTS ===

    public void addAnnouncement(String announcement) {
        announcements.add(announcement);
    }

    public List<String> getAnnouncements() {
        return Collections.unmodifiableList(announcements);
    }

    @Override
    public String toString() {
        return "Day:\n"
                + "  Nominations: " + nominations + "\n"
                + "  Execution: " + execution + "\n"
                + "  Deaths: " + deaths + "\n"
                + "  Announcements: " + announcements;
    }
}
