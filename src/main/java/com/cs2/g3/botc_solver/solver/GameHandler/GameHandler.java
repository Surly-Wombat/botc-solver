package com.cs2.g3.botc_solver.solver.GameHandler;

import com.microsoft.z3.Model;
import com.cs2.g3.botc_solver.enums.Role;
import com.cs2.g3.botc_solver.enums.RoleType;
import com.cs2.g3.botc_solver.solver.GameState;
import com.cs2.g3.botc_solver.solver.Information;
import com.cs2.g3.botc_solver.solver.Limitation;
import com.cs2.g3.botc_solver.solver.constraint_translation.GameSolver;
import com.microsoft.z3.BoolExpr;
import com.microsoft.z3.Context;
import com.microsoft.z3.Status;

import java.util.Objects;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/** Builds BotC limitations from game facts and delegates solving to GameSolver. */
public final class GameHandler implements AutoCloseable {
    private final GameState gameState;
    private final Context context;
    private final GameSolver gameSolver;
    private final Map<Assignment, BoolExpr> assignments = new HashMap<>();
    private final List<Limitation> limitations = new ArrayList<>();

    private record Assignment(int playerIndex, String roleId) { }

    public GameHandler(GameState gameState) {
        this.gameState = Objects.requireNonNull(gameState, "gameState");
        this.context = new Context();
        this.gameSolver = new GameSolver(context);
    }

    /** Convert the setup facts in the game state into a shared limitation tree. */
    public void addSetupConstraints() {
        int playerCount = gameState.getNumPlayers();
        List<String> roleIds = Arrays.stream(Role.values()).map(Role::getID).toList();
        if (roleIds.isEmpty()) throw new IllegalStateException("Game setup has no roles");
        if (roleIds.stream().distinct().count() != roleIds.size()) {
            throw new IllegalStateException("Game setup role ids must be unique");
        }

        List<Limitation> setup = new ArrayList<>();
        for (int player = 0; player < playerCount; player++) {
            final int currPlayer = player;
        	BoolExpr[] choices = roleIds.stream().map(roleId -> assignment(currPlayer, roleId))
                    .toArray(BoolExpr[]::new);
            setup.add(Limitation.expression(context.mkAnd(context.mkOr(choices), context.mkAtMost(choices, 1))));
        }
        for (String roleId : roleIds) {
            BoolExpr[] owners = new BoolExpr[playerCount];
            for (int player = 0; player < playerCount; player++) owners[player] = assignment(player, roleId);
            setup.add(Limitation.expression(context.mkAtMost(owners, 1)));
        }

        Map<RoleType, List<String>> roleIdsByType = new EnumMap<>(RoleType.class);
        for (Role role : Role.values()) {
            roleIdsByType.computeIfAbsent(role.getType(), ignored -> new ArrayList<>()).add(role.getID());
        }
        for (RoleType roleType : RoleType.values()) {
            Integer expected = gameState.getRoleTypeCounts().get(roleType);
            if (expected == null) {
                throw new IllegalStateException("Game setup is missing a count for " + roleType);
            }
            List<BoolExpr> roles = new ArrayList<>();
            for (int player = 0; player < playerCount; player++) {
                for (String roleId : roleIdsByType.getOrDefault(roleType, List.of())) {
                    roles.add(assignment(player, roleId));
                }
            }
            BoolExpr[] variables = roles.toArray(BoolExpr[]::new);
            setup.add(Limitation.expression(roles.isEmpty() ? context.mkBool(expected == 0)
                    : context.mkAnd(context.mkAtLeast(variables, expected), context.mkAtMost(variables, expected))));
        }
        addLimitation(Limitation.all(setup));
    }

    /** Submit a limitation built from a claim or other game information. */
    public void addLimitation(Limitation limitation) {
        Objects.requireNonNull(limitation, "limitation");
        gameSolver.addConstraint(toExpression(limitation));
        limitations.add(limitation);
    }

    public void addInfo(Information information) {
        Objects.requireNonNull(information, "information");
        addLimitation(information.getLimitation());
    }

    public Status solve() {
        return gameSolver.check();
    }

    public Model getModel() {
        return gameSolver.getModel();
    }

    @Override
    public void close() {
        gameSolver.close();
        context.close();
    }

    private BoolExpr assignment(int playerIndex, String roleId) {
        Assignment key = new Assignment(playerIndex, roleId);
        return assignments.computeIfAbsent(key, ignored -> context.mkBoolConst(
                "player_" + playerIndex + "_role_" + roleId));
    }

    private BoolExpr toExpression(Limitation limitation) {
        return switch (limitation.operator()) {
            case AND -> context.mkAnd(toExpressions(limitation));
            case OR -> context.mkOr(toExpressions(limitation));
            case EXPRESSION -> limitation.expression();
        };
    }

    private BoolExpr[] toExpressions(Limitation limitation) {
        return limitation.children().stream().map(this::toExpression).toArray(BoolExpr[]::new);
    }
}
