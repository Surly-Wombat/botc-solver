package com.cs2.g3.botc_solver.solver.constraint_translation;

import com.cs2.g3.botc_solver.solver.GameHandler.GameHandler;
import com.cs2.g3.botc_solver.enums.Role;
import com.cs2.g3.botc_solver.solver.Limitation;

import java.util.List;
import java.util.Objects;

public final class PlayerNotRoleConstraint {

    private final int playerIndex;
    private final List<Role> roles;

    public PlayerNotRoleConstraint(int playerIndex, Role... roles) {
        this(playerIndex, List.of(roles));
    }

    public PlayerNotRoleConstraint(int playerIndex, List<Role> roles) {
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
            .map(role -> gameHandler.playerDoesNotHaveRole(playerIndex, role))
            .toList();

        return Limitation.all(limitations);
    }
}