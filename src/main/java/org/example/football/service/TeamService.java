package org.example.football.service;

import org.example.football.dto.CreateTeamRequest;
import org.example.football.dto.TeamDto;
import org.example.football.entity.Player;
import org.example.football.entity.Team;
import org.example.football.exception.DuplicateResourceException;
import org.example.football.mapper.TeamMapper;
import org.example.football.repository.TeamRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Service métier pour la gestion des équipes. */
@Service
@Transactional(readOnly = true)
public class TeamService {

    private static final Logger log = LoggerFactory.getLogger(TeamService.class);
    private static final Set<String> ALLOWED_SORT = Set.of("name","acronym","budget");

    private final TeamRepository teamRepository;

    public TeamService(TeamRepository teamRepository) { this.teamRepository = teamRepository; }

    public Page<TeamDto> list(int page, int size, List<String> sorts) {
        Sort sort = buildSort(sorts);
        Pageable pageable = PageRequest.of(page, size, sort);
        return teamRepository.findAll(pageable).map(TeamMapper::toDto);
    }

    private Sort buildSort(List<String> sorts) {
        if (sorts == null || sorts.isEmpty()) return Sort.by("name").ascending();
        List<Sort.Order> orders = sorts.stream().map(s -> {
            String[] parts = s.split(",");
            String field = parts[0].trim();
            if (!ALLOWED_SORT.contains(field)) throw new IllegalArgumentException("Tri interdit sur le champ: " + field);
            Sort.Direction dir = (parts.length > 1 && parts[1].equalsIgnoreCase("desc")) ? Sort.Direction.DESC : Sort.Direction.ASC;
            return new Sort.Order(dir, field);
        }).collect(Collectors.toList());
        return Sort.by(orders);
    }

    @Transactional
    public TeamDto create(CreateTeamRequest req) {
        teamRepository.findByNameIgnoreCase(req.name()).ifPresent(t -> { throw new DuplicateResourceException("Name already exists"); });
        teamRepository.findByAcronymIgnoreCase(req.acronym()).ifPresent(t -> { throw new DuplicateResourceException("Acronym already exists"); });
        Team team = new Team(req.name(), req.acronym(), req.budget());
        if (req.players() != null) {
            req.players().forEach(p -> team.addPlayer(new Player(p.name(), p.position())));
        }
        Team saved = teamRepository.save(team);
        log.info("Team created id={} name={} players={}", saved.getId(), saved.getName(), saved.getPlayers().size());
        return TeamMapper.toDto(saved);
    }
}

