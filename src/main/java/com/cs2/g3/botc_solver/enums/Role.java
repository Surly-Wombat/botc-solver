package com.cs2.g3.botc_solver.enums;

public enum Role {
    // === TOWNSFOLK ===
    WASHERWOMAN("washerwoman", RoleType.TOWNSFOLK),
    LIBRARIAN("librarian", RoleType.TOWNSFOLK),
    INVESTIGATOR("investigator", RoleType.TOWNSFOLK),
    CHEF("chef", RoleType.TOWNSFOLK),
    EMPATH("empath", RoleType.TOWNSFOLK),
    FORTUNE_TELLER("fortune-teller", RoleType.TOWNSFOLK),
    UNDERTAKER("undertaker", RoleType.TOWNSFOLK),
    MONK("monk", RoleType.TOWNSFOLK),
    RAVENKEEPER("ravenkeeper", RoleType.TOWNSFOLK),
    VIRGIN("virgin", RoleType.TOWNSFOLK),
    SLAYER("slayer", RoleType.TOWNSFOLK),
    SOLDIER("soldier", RoleType.TOWNSFOLK),
    MAYOR("mayor", RoleType.TOWNSFOLK),

    // === OUTSIDERS ===
    BUTLER("butler", RoleType.OUTSIDER),
    DRUNK("drunk", RoleType.OUTSIDER),
    RECLUSE("recluse", RoleType.OUTSIDER),
    SAINT("saint", RoleType.OUTSIDER),

    // === MINIONS ===
    POISONER("poisoner", RoleType.MINION),
    SPY("spy", RoleType.MINION),
    SCARLET_WOMAN("scarlet-woman", RoleType.MINION),
    BARON("baron", RoleType.MINION),

    // === DEMON ===
    IMP("imp", RoleType.DEMON);
	
	private final String roleID;
	private final RoleType type;
	
	Role(String roleID, RoleType type) {
		this.roleID = roleID;
		this.type = type;
	}
	
	public String getID() {
		return roleID;
	}
	
	public RoleType getType() {
		return type;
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