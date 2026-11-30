package com.cs2.g3.botc_solver.enums;

public enum Role {
    // === TOWNSFOLK ===
    WASHERWOMAN("washerwoman"),
    LIBRARIAN("librarian"),
    INVESTIGATOR("investigator"),
    CHEF("chef"),
    EMPATH("empath"),
    FORTUNE_TELLER("fortune-teller"),
    UNDERTAKER("undertaker"),
    MONK("monk"),
    RAVENKEEPER("ravenkeeper"),
    VIRGIN("virgin"),
    SLAYER("slayer"),
    SOLDIER("soldier"),
    MAYOR("mayor"),

    // === OUTSIDERS ===
    BUTLER("butler"),
    DRUNK("drunk"),
    RECLUSE("recluse"),
    SAINT("saint"),

    // === MINIONS ===
    POISONER("poisoner"),
    SPY("spy"),
    SCARLET_WOMAN("scarlet-woman"),
    BARON("baron"),

    // === DEMON ===
    IMP("imp");
	
	private final String roleID;
	
	Role(String roleID) {
		this.roleID = roleID;
	}
	
	public String getID() {
		return roleID;
	}
	
	public static Role fromID(String id) {
		for (Role r : Role.values()) {
            if (r.roleID.equals(id)) {
                return r;
            }
        }
        return null;
	}
}