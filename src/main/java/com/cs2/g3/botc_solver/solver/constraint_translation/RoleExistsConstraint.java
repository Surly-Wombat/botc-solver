package com.cs2.g3.botc_solver.solver.constraint_translation;

import com.cs2.g3.botc_solver.solver.GameHandler.GameHandler;
import com.cs2.g3.botc_solver.enums.Role;
import com.cs2.g3.botc_solver.solver.Limitation;

import java.util.Objects;

public final class RoleExistsConstraint {

    private final Role role;

    public RoleExistsConstraint(Role role) {
        this.role = Objects.requireNonNull(role, "role");
    }

    public Limitation getLimitation(GameHandler gameHandler) {
        return gameHandler.roleExists(role);
    }
}