package com.cs2.g3.botc_solver.solver.constraint_translation;

import com.cs2.g3.botc_solver.solver.Limitation;
import com.microsoft.z3.BoolExpr;
import com.microsoft.z3.Context;
import com.microsoft.z3.Model;
import com.microsoft.z3.Solver;
import com.microsoft.z3.Status;

import java.util.Objects;

/** Applies generic limitation trees to a Z3 solver. */
public final class GameSolver implements AutoCloseable {
    private final Solver solver;
    private boolean closed;

    public GameSolver(Context context) {
        solver = Objects.requireNonNull(context, "context").mkSolver();
    }

    public void addConstraint(BoolExpr constraint) {
        ensureOpen();
        solver.add(Objects.requireNonNull(constraint, "constraint"));
    }
    
    public BoolExpr[] getConstraints() {
        return solver.getAssertions();
    }

    public Status check() {
        ensureOpen();
        return solver.check();
    }

    /** The model is available after a satisfiable check. */
    public Model getModel() {
        ensureOpen();
        return solver.getModel();
    }

    private void ensureOpen() {
        if (closed) throw new IllegalStateException("GameSolver is closed");
    }

    @Override
    public void close() {
        closed = true;
    }
}
