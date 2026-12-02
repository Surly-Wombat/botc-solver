
package com.cs2.g3.botc_solver.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cs2.g3.botc_solver.dto.PlayerRolesDTO;
import com.cs2.g3.botc_solver.service.GamestateService;

@RestController
@RequestMapping("/gamestates")
public class GamestateController {

    private final GamestateService gamestateService;

    public GamestateController(GamestateService gamestateService) {
        this.gamestateService = gamestateService;
    }

    @GetMapping
    public ResponseEntity<?> getGamestate(@RequestParam String gameId) {
        try {
            List<PlayerRolesDTO> results = gamestateService.calculateGamestates(gameId);
            return ResponseEntity.ok(results);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
