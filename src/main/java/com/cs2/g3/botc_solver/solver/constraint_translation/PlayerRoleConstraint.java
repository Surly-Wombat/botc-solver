package com.cs2.g3.botc_solver.solver.constraint_translation;

import com.cs2.g3.botc_solver.solver.GameHandler.GameHandler;
import com.cs2.g3.botc_solver.enums.Role;
import com.cs2.g3.botc_solver.solver.Limitation;

import java.util.List;
import java.util.Objects;

public final class PlayerRoleConstraint {

    private final int playerIndex;
    private final List<Role> roles;

    public PlayerRoleConstraint(int playerIndex, Role... roles) {
        this(playerIndex, List.of(roles));
    }

    public PlayerRoleConstraint(int playerIndex, List<Role> roles) {
        this.playerIndex = playerIndex;
        this.roles = List.copyOf(
            Objects.requireNonNull(roles, "roles")
        );

        if (this.roles.isEmpty()) {
            throw new IllegalArgumentException(
                "At least one role must be provided"
            );
        }
    }

    public Limitation getLimitation(GameHandler gameHandler) {
        List<Limitation> limitations = roles.stream()
            .map(roleId -> gameHandler.playerHasRole(playerIndex, roleId))
            .toList();

        return Limitation.any(limitations);
    }
}