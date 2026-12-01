
/* === RoleClaim ===
 * This class represents one role a player claims to be
 * and information they claim to have learned each day
 * 
 * ASSUMPTION: if player is good, they're one of the roles they've claimed (no good bluffing)
 * this assumption could be relaxed
 */

package com.cs2.g3.botc_solver.solver;

import java.util.*;

public class RoleClaim {

    private final Role role;

    // Index 0 = Night 1, index 1 = Night 2, etc.
    private ArrayList<String> nightInfo;

    // Whether a one-time ability has been used.
    private boolean abilityUsed;

    // === CONSTRUCTORS ===

    public RoleClaim(Role role) {
        this.role = Objects.requireNonNull(role);
        this.nightInfo = new ArrayList<>();
        this.abilityUsed = false;
    }

    public RoleClaim(Role role, ArrayList<String> nightInfo) {
        this.role = Objects.requireNonNull(role);
        this.nightInfo = new ArrayList<>(nightInfo);
        this.abilityUsed = false;
    }

    public RoleClaim(Role role, boolean abilityUsed) {
        this.role = Objects.requireNonNull(role);
        this.nightInfo = new ArrayList<>();
        this.abilityUsed = abilityUsed;
    }

    // === GETTERS ===

    public Role getRole() {
        return role;
    }

    public List<String> getNightInfo() {
        return Collections.unmodifiableList(nightInfo);
    }

    public boolean hasUsedAbility() {
        return abilityUsed;
    }

    // === MODIFIERS ===

    public void addNightInfo(String info) {
        nightInfo.add(info);
    }

    public void setAbilityUsed(boolean used) {
        abilityUsed = used;
    }

    @Override
    public String toString() {
        return role + " (Night Info: " + nightInfo
                + ", Ability Used: " + abilityUsed + ")";
    }
}

 