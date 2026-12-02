package com.cs2.g3.botc_solver.solver.GameHandler;

import com.microsoft.z3.Model;
import com.microsoft.z3.Solver;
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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
    private final Map<Integer, BoolExpr> redHerrings = new HashMap<>();
    private final List<Limitation> limitations = new ArrayList<>();
    
    private static final Logger log = LoggerFactory.getLogger(GameHandler.class);

    private record Assignment(int playerIndex, String roleId) { }

    public GameHandler(GameState gameState) {
        this.gameState = Objects.requireNonNull(gameState, "gameState");
        this.context = new Context();
        this.gameSolver = new GameSolver(context);
    }
    
    public GameState getGameState() {
    	return this.gameState;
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

        BoolExpr baronExists = toExpression(roleExists(Role.BARON));

        for (RoleType roleType : RoleType.values()) {
            Integer expected = gameState.getRoleTypeCounts().get(roleType);
            if (expected == null) {
                throw new IllegalStateException("Game setup is missing a count for " + roleType);
            }

            // Baron modifies the setup: -2 Townsfolk, +2 Outsiders.
            int baronAdjustment = roleType == RoleType.TOWNSFOLK ? -2
                    : roleType == RoleType.OUTSIDER ? 2 : 0;

            List<BoolExpr> roles = new ArrayList<>();
            for (int player = 0; player < playerCount; player++) {
                for (String roleId : roleIdsByType.getOrDefault(roleType, List.of())) {
                    roles.add(assignment(player, roleId));
                }
            }

            BoolExpr[] variables = roles.toArray(BoolExpr[]::new);

            BoolExpr normalCount = roles.isEmpty()
                    ? context.mkBool(expected == 0)
                    : context.mkAnd(
                            context.mkAtLeast(variables, expected),
                            context.mkAtMost(variables, expected));

            int adjustedExpected = expected + baronAdjustment;

            BoolExpr adjustedCount = roles.isEmpty()
                    ? context.mkBool(adjustedExpected == 0)
                    : context.mkAnd(
                            context.mkAtLeast(variables, adjustedExpected),
                            context.mkAtMost(variables, adjustedExpected));

            setup.add(Limitation.expression(
                    context.mkAnd(
                            context.mkImplies(baronExists, adjustedCount),
                            context.mkImplies(context.mkNot(baronExists), normalCount)
                    )
            ));
        }
        
     // Red Herring constraints
        BoolExpr[] redHerringVariables = new BoolExpr[playerCount];

        for (int player = 0; player < playerCount; player++) {
            BoolExpr redHerring = redHerring(player);
            redHerringVariables[player] = redHerring;
        }

        // Exactly one Red Herring iff the Fortune Teller exists.
        BoolExpr fortuneTellerExists = toExpression(roleExists(Role.FORTUNE_TELLER));

        setup.add(Limitation.expression(
            context.mkAnd(
                context.mkImplies(
                    fortuneTellerExists,
                    context.mkAnd(
                        context.mkAtLeast(redHerringVariables, 1),
                        context.mkAtMost(redHerringVariables, 1)
                    )
                ),
                context.mkImplies(
                    context.mkNot(fortuneTellerExists),
                    context.mkAtMost(redHerringVariables, 0)
                )
            )
        ));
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
    
    public Limitation playerHasRole(int playerIndex, Role role) {
        if (playerIndex < 0 || playerIndex >= gameState.getNumPlayers()) {
            throw new IllegalArgumentException("Invalid player index");
        }

        Objects.requireNonNull(role, "role");

        return Limitation.expression(assignment(playerIndex, role.getID()));
    }
    
    public Limitation playerDoesNotHaveRole(int playerIndex, Role role) {
        if (playerIndex < 0 || playerIndex >= gameState.getNumPlayers()) {
            throw new IllegalArgumentException("Invalid player index");
        }

        Objects.requireNonNull(role, "role");

        return Limitation.expression(
            context.mkNot(assignment(playerIndex, role.getID()))
        );
    }
    
    public Limitation roleExists(Role role) {
        Objects.requireNonNull(role, "role");

        List<Limitation> limitations = new ArrayList<>();

        for (int player = 0; player < gameState.getNumPlayers(); player++) {
            limitations.add(playerHasRole(player, role));
        }

        return Limitation.any(limitations);
    }
    
    public Limitation playerIsRedHerring(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= gameState.getNumPlayers()) {
            throw new IllegalArgumentException("Invalid player index");
        }

        return Limitation.expression(redHerring(playerIndex));
    }
    
    public Limitation negate(Limitation limitation) {
        return Limitation.expression(
            context.mkNot(toExpression(limitation))
        );
    }

    public Status solve() {
        return gameSolver.check();
    }

    public Model getModel() {
        return gameSolver.getModel();
    }
    
    public Map<Integer, List<String>> getTrueAssignments() {
        Model model = getModel();

        Map<Integer, List<String>> result = new HashMap<>();

        for (Map.Entry<Assignment, BoolExpr> entry : assignments.entrySet()) {
            Assignment assignment = entry.getKey();
            BoolExpr variable = entry.getValue();

            if (model.eval(variable, true).isTrue()) {
                result.computeIfAbsent(
                    assignment.playerIndex(),
                    ignored -> new ArrayList<>()
                ).add(assignment.roleId());
            }
        }

        return result;
    }
    
    /**
     * Returns every valid model, containing only assignments that evaluate to true.
     *
     * Each map represents one valid game configuration:
     *   Player index -> List of roles assigned to that player.
     */
    public List<Map<Integer, List<String>>> getAllValidAssignments() {
        List<Map<Integer, List<String>>> results = new ArrayList<>();

        Solver solver = context.mkSolver();
        solver.add(gameSolver.getConstraints());

        BoolExpr[] assignmentVariables =
            assignments.values().toArray(new BoolExpr[0]);

        Assignment[] assignmentKeys =
            assignments.keySet().toArray(new Assignment[0]);

        while (solver.check() == Status.SATISFIABLE) {

            Model model = solver.getModel();

            Map<Integer, List<String>> result = new HashMap<>();
            List<BoolExpr> trueAssignments = new ArrayList<>();

            for (int i = 0; i < assignmentVariables.length; i++) {
                BoolExpr variable = assignmentVariables[i];

                if (model.eval(variable, true).isTrue()) {
                    Assignment assignment = assignmentKeys[i];

                    result.computeIfAbsent(
                        assignment.playerIndex(),
                        ignored -> new ArrayList<>()
                    ).add(assignment.roleId());

                    trueAssignments.add(variable);
                }
            }

            results.add(result);

            // Block this exact assignment.
            solver.add(context.mkNot(
                context.mkAnd(trueAssignments.toArray(new BoolExpr[0]))
            ));

            if (results.size() % 500 == 0) {
                log.info("Calculated {} solutions", results.size());
            }
            
            if(results.size() >= 25000) break;
        }

        return results;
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
    
    private BoolExpr redHerring(int playerIndex) {
        return redHerrings.computeIfAbsent(
            playerIndex,
            ignored -> context.mkBoolConst(
                "player_" + playerIndex + "_red_herring"
            )
        );
    }

	private BoolExpr toExpression(Limitation limitation) {
	    return switch (limitation.operator()) {
	        case AND -> context.mkAnd(toExpressions(limitation));
	
	        case OR -> context.mkOr(toExpressions(limitation));
	
	        case XOR -> context.mkAnd(
	            context.mkAtMost(toExpressions(limitation), 1),
	            context.mkAtLeast(toExpressions(limitation), 1)
	        );
	
	        case EXACTLY -> exactlyExpression(limitation);
	
	        case EXPRESSION -> limitation.expression();
	    };
	}
	
	/**
	 * Returns a constraint requiring exactly the specified number
	 * of child limitations to evaluate to true.
	 */
	private BoolExpr exactlyExpression(Limitation limitation) {
	    BoolExpr[] expressions = toExpressions(limitation);
	    int count = limitation.count();
	
	    return context.mkAnd(
	        context.mkAtLeast(expressions, count),
	        context.mkAtMost(expressions, count)
	    );
	}
	
	private BoolExpr[] toExpressions(Limitation limitation) {
	    return limitation.children()
	        .stream()
	        .map(this::toExpression)
	        .toArray(BoolExpr[]::new);
	}

}
