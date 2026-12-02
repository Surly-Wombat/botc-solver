package com.cs2.g3.botc_solver.solver;

import com.microsoft.z3.BoolExpr;

import java.util.List;
import java.util.Objects;

/** A generic boolean limitation tree. */
public final class Limitation {
    public enum Operator { AND, OR, XOR, EXPRESSION }

    private final Operator operator;
    private final List<Limitation> children;
    private final BoolExpr expression;

    private Limitation(Operator operator, List<Limitation> children, BoolExpr expression) {
        this.operator = operator;
        this.children = List.copyOf(children);
        this.expression = expression;
    }

    public static Limitation all(Limitation... children) {
        return all(List.of(children));
    }

    public static Limitation any(Limitation... children) {
        return any(List.of(children));
    }

    public static Limitation all(List<Limitation> children) {
        return branch(Operator.AND, children);
    }

    public static Limitation any(List<Limitation> children) {
        return branch(Operator.OR, children);
    }
    
    public static Limitation exactlyOne(Limitation... children) {
        return branch(Operator.XOR, List.of(children));
    }

    public static Limitation expression(BoolExpr expression) {
        return new Limitation(Operator.EXPRESSION, List.of(), Objects.requireNonNull(expression, "expression"));
    }

    private static Limitation branch(Operator operator, List<Limitation> children) {
        Objects.requireNonNull(children, "children");
        if (children.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Limitation children must not contain null");
        }
        return new Limitation(operator, children, null);
    }

    public Operator operator() { return operator; }
    public List<Limitation> children() { return children; }
    public BoolExpr expression() { return expression; }
}
