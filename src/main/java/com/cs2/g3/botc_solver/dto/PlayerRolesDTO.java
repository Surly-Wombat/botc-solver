package com.cs2.g3.botc_solver.dto;

import java.util.List;

public class PlayerRolesDTO {
    public int player;
    public List<RoleAssignmentDTO> roles;

    public PlayerRolesDTO(int player, List<RoleAssignmentDTO> roles) {
        this.player = player;
        this.roles = roles;
    }
}