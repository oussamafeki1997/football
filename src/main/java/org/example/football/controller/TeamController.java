package org.example.football.controller;

import jakarta.validation.Valid;
import org.example.football.dto.CreateTeamRequest;
import org.example.football.dto.TeamDto;
import org.example.football.service.TeamService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/** Contrôleur REST */
@RestController
@RequestMapping("/api/teams")
public class TeamController {

    private final TeamService service;

    public TeamController(TeamService service) { this.service = service; }

    @GetMapping
    public Page<TeamDto> list(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              @RequestParam(name = "sort", required = false) List<String> sorts) {
        if (size < 1 || size > 100) size = 10;
        return service.list(page, size, sorts);
    }

    @PostMapping
    public ResponseEntity<TeamDto> create(@Valid @RequestBody CreateTeamRequest request) {
        TeamDto created = service.create(request);
        return ResponseEntity.created(URI.create("/api/teams/" + created.id())).body(created);
    }
}

