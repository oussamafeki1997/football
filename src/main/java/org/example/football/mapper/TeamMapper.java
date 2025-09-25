package org.example.football.mapper;

import org.example.football.dto.PlayerDto;
import org.example.football.dto.TeamDto;
import org.example.football.entity.Team;

import java.util.stream.Collectors;

/** Mapper utilitaire entre entités et DTOs (package mapper). */
public final class TeamMapper {
    private TeamMapper() {}

    public static TeamDto toDto(Team team) {
        return new TeamDto(
                team.getId(),
                team.getName(),
                team.getAcronym(),
                team.getBudget(),
                team.getPlayers().stream()
                        .map(p -> new PlayerDto(p.getId(), p.getName(), p.getPosition()))
                        .collect(Collectors.toList())
        );
    }
}

