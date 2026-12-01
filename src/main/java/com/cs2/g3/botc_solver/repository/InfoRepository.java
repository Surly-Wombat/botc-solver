package com.cs2.g3.botc_solver.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cs2.g3.botc_solver.entity.Info;

@Repository
public interface InfoRepository extends JpaRepository<Info, String> {
	List<Info> findAllByGameId(String gameId);
}
