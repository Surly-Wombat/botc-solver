package com.cs2.g3.botc_solver.solver;

import java.util.List;
import java.util.Map;

import com.cs2.g3.botc_solver.enums.RoleType;

public class Script {
    private List<Role> roles;
    private SetupRules setupRules;
}

class SetupRules {
    private Map<RoleType, Integer> characterCounts;
}
