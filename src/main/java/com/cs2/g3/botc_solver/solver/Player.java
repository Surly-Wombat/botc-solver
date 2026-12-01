package botcSolver;

import java.util.*;

/* === PLAYER ===
 * This class represents a person playing the game and the claims they have made.
 *
 * ASSUMPTION: if player is good, they're one of the roles they've claimed (no good bluffing)
 * this assumption could be relaxed
 *
 * Claimed characters contain given info for each role and can generate predicates
 * e.g. Alice's claims are Soldier (), Chef (N1: 1), Empath (N1: 0, N2: 1)
 */

package com.cs2.g3.botc_solver.solver;

import java.util.*;

public class Player {

    private final int seat;
    private final boolean isYou;

    private boolean alive;

    // Every character this player has claimed.
    private ArrayList<RoleClaim> roleClaims;

    public Player(int seat, boolean alive, boolean isYou) {
        if (seat < 1) {
            throw new IllegalArgumentException(
                    "Seat numbers must be 1 or greater.");
        }

        this.seat = seat;
        this.alive = alive;
        this.isYou = isYou;
        this.roleClaims = new ArrayList<>();
    }

    // === GETTERS ===

    public int getSeat() {
        return seat;
    }

    public boolean isYou() {
        return isYou;
    }

    public boolean isAlive() {
        return alive;
    }

    public List<RoleClaim> getRoleClaims() {
        return Collections.unmodifiableList(roleClaims);
    }

    // === MODIFIERS ===

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    public void addClaim(RoleClaim claim) {
        roleClaims.add(Objects.requireNonNull(claim));
    }

    public boolean removeClaim(RoleClaim claim) {
        return roleClaims.remove(claim);
    }

    @Override
    public String toString() {
        return "Player " + seat
                + (isYou ? " (You)" : "")
                + " | Alive: " + alive
                + " | Claims: " + roleClaims;
    }
}

