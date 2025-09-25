package org.example.football.repository;

import org.example.football.entity.Team;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Repository JPA pour Team (package repository). */
public interface TeamRepository extends JpaRepository<Team, Long> {
    Optional<Team> findByNameIgnoreCase(String name);
    Optional<Team> findByAcronymIgnoreCase(String acronym);

    @Override
    @EntityGraph(attributePaths = "players")
    Page<Team> findAll(Pageable pageable);
}

