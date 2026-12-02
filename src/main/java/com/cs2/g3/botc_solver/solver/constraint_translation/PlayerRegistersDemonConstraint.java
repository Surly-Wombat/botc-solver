package com.cs2.g3.botc_solver.solver.constraint_translation;

import com.cs2.g3.botc_solver.solver.GameHandler.GameHandler;
import com.cs2.g3.botc_solver.enums.Role;
import com.cs2.g3.botc_solver.solver.Limitation;

import java.util.List;

public final class PlayerRegistersDemonConstraint {

    private final int playerIndex;

    public PlayerRegistersDemonConstraint(int playerIndex) {
        this.playerIndex = playerIndex;
    }

    public Limitation getLimitation(GameHandler gameHandler) {
        return Limitation.any(
            new PlayerRoleConstraint(
                playerIndex,
                Role.IMP,
                Role.RECLUSE
            ).getLimitation(gameHandler),
            gameHandler.playerIsRedHerring(playerIndex)
        );
    }
}