package com.cs2.g3.botc_solver.enums;

public enum InfoType {
	OWN_ROLE("own-role"),
	ROLE_INFO("role-info"),
	EXECUTION("execution"),
	DEATH("death"),
	NO_DEATH("no-death"),
	VIRGIN_DEATH("virgin-death"),
	VIRGIN_SURVIVAL("virgin-survival"),
	SLAYER("slayer"),
	SINGLE_CLAIM("single-claim"),
	MULTIPLE_CLAIM("multiple-claim"),
	INFO_CLAIM("info-claim"),
	SOCIAL_READ("social-read");
	
	private final String typeID;
	
	InfoType(String typeID) {
		this.typeID = typeID;
	}
	
	public String getID() {
		return typeID;
	}
	
	public static InfoType fromID(String id) {
		for (InfoType t : InfoType.values()) {
            if (t.typeID.equals(id)) {
                return t;
            }
        }
        return null;
	}	
}
