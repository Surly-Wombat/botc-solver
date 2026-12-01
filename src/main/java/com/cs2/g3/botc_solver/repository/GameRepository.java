package com.cs2.g3.botc_solver.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cs2.g3.botc_solver.entity.Game;

@Repository
public interface GameRepository extends JpaRepository<Game, String> {
}
