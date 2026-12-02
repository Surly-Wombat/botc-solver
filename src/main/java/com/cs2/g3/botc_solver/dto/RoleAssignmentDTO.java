package com.cs2.g3.botc_solver.dto;

public class RoleAssignmentDTO {
    public String role;
    public int count;
    public int total;
    public double percentage;

    public RoleAssignmentDTO(
        String role,
        int count,
        int total,
        double percentage
    ) {
        this.role = role;
        this.count = count;
        this.total = total;
        this.percentage = percentage;
    }

    public double percentage() {
        return percentage;
    }
}