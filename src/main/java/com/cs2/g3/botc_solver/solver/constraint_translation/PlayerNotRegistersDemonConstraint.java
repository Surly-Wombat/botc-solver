package com.cs2.g3.botc_solver.solver.constraint_translation;

import com.cs2.g3.botc_solver.solver.GameHandler.GameHandler;
import com.cs2.g3.botc_solver.enums.Role;
import com.cs2.g3.botc_solver.solver.Limitation;

public final class PlayerNotRegistersDemonConstraint {

    private final int playerIndex;

    public PlayerNotRegistersDemonConstraint(int playerIndex) {
        this.playerIndex = playerIndex;
    }

    public Limitation getLimitation(GameHandler gameHandler) {
        Limitation notImp = new PlayerNotRoleConstraint(
            playerIndex,
            Role.IMP
        ).getLimitation(gameHandler);

        Limitation isRedHerring = gameHandler.playerIsRedHerring(playerIndex);

        return Limitation.all(
            notImp,
            gameHandler.negate(isRedHerring)
        );
    }
}