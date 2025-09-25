package org.example.football.team;

import org.example.football.dto.CreateTeamRequest;
import org.example.football.dto.TeamDto;
import org.example.football.exception.DuplicateResourceException;
import org.example.football.repository.TeamRepository;
import org.example.football.service.TeamService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class TeamServiceTest {

    @Autowired
    private TeamService service;

    @Autowired
    private TeamRepository repository;

    @BeforeEach
    void cleanup() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("Création d'une équipe sans joueurs")
    void createTeamWithoutPlayers() {
        CreateTeamRequest req = new CreateTeamRequest("Paris Saint Germain","PSG", new BigDecimal("100000000"), List.of());
        TeamDto dto = service.create(req);
        assertThat(dto.id()).isNotNull();
        assertThat(dto.players()).isEmpty();
    }

    @Test
    @DisplayName("Création d'une équipe avec joueurs")
    void createTeamWithPlayers() {
        CreateTeamRequest.CreatePlayerRequest p1 = new CreateTeamRequest.CreatePlayerRequest("Mbappé","ATT");
        CreateTeamRequest.CreatePlayerRequest p2 = new CreateTeamRequest.CreatePlayerRequest("Donnarumma","GK");
        CreateTeamRequest req = new CreateTeamRequest("Equipe 1","EQ1", new BigDecimal("500000"), List.of(p1,p2));
        TeamDto dto = service.create(req);
        assertThat(dto.players()).hasSize(2);
    }

    @Test
    @DisplayName("Doublon nom ou acronyme -> exception")
    void duplicateNameOrAcronym() {
        CreateTeamRequest req1 = new CreateTeamRequest("Team A","TA", new BigDecimal("10"), List.of());
        service.create(req1);
        CreateTeamRequest req2 = new CreateTeamRequest("Team A","TB", new BigDecimal("20"), List.of());
        assertThatThrownBy(() -> service.create(req2)).isInstanceOf(DuplicateResourceException.class);
        CreateTeamRequest req3 = new CreateTeamRequest("Team B","TA", new BigDecimal("30"), List.of());
        assertThatThrownBy(() -> service.create(req3)).isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    @DisplayName("Pagination et tri")
    void paginationAndSort() {
        for (int i=1;i<=5;i++) {
            service.create(new CreateTeamRequest("Team"+i, "T"+i, new BigDecimal("100"+i), List.of()));
        }
        var page = service.list(0,2,List.of("name,desc"));
        assertThat(page.getSize()).isEqualTo(2);
        assertThat(page.getTotalElements()).isEqualTo(5);
        // Tri desc sur name => Team5 d'abord
        assertThat(page.getContent().get(0).name()).isEqualTo("Team5");
    }

    @Test
    @DisplayName("Tri invalide -> IllegalArgumentException")
    void invalidSort() {
        assertThatThrownBy(() -> service.list(0,10,List.of("xss,asc")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Tri interdit");
    }
}
