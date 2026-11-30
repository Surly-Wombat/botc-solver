package com.cs2.g3.botc_solver.solver.constraint_translation;
public interface PredicateGenerator {
    BoolExpr generate(GameState gameState);
}
