
// === Night ===
//This class stores public information associated with a particular night.

package com.cs2.g3.botc_solver.solver;

import java.util.*;

public class Night {

    // Publicly known deaths during this night.
    private ArrayList<Player> deaths;

    // Other public announcements.
    private ArrayList<String> announcements;

    public Night() {
        deaths = new ArrayList<>();
        announcements = new ArrayList<>();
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
        return "Night:\n"
                + "  Deaths: " + deaths + "\n"
                + "  Announcements: " + announcements;
    }
}
