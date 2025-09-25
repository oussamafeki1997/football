package org.example.football.team;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.football.dto.CreateTeamRequest;
import org.example.football.repository.TeamRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TeamControllerIT {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    TeamRepository teamRepository;

    @BeforeEach
    void setup() {
        teamRepository.deleteAll();
    }

    @Test
    @DisplayName("POST /api/teams crée une équipe avec joueurs")
    void createTeam() throws Exception {
        var players = List.of(
                new CreateTeamRequest.CreatePlayerRequest("Player A","ATT"),
                new CreateTeamRequest.CreatePlayerRequest("Player B","MID")
        );
        var req = new CreateTeamRequest("My Team","MT", new BigDecimal("12345.67"), players);

        mockMvc.perform(post("/api/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/api/teams/")))
                .andExpect(jsonPath("$.name").value("My Team"))
                .andExpect(jsonPath("$.players", hasSize(2)));
    }

    @Test
    @DisplayName("GET /api/teams pagination & tri desc sur name")
    void listTeamsSorted() throws Exception {
        for (int i=1;i<=5;i++) {
            var req = new CreateTeamRequest("Team"+i, "T"+i, new BigDecimal("10"+i), List.of());
            mockMvc.perform(post("/api/teams")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/teams")
                        .param("page","0")
                        .param("size","2")
                        .param("sort","name,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.content[0].name").value("Team5"));
    }

    @Test
    @DisplayName("POST /api/teams validation négative budget -> 400")
    void createInvalidBudget() throws Exception {
        var req = new CreateTeamRequest("Bad Team","BT", new BigDecimal("-1"), List.of());
        mockMvc.perform(post("/api/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("GET /api/teams tri interdit -> 400")
    void invalidSortField() throws Exception {
        mockMvc.perform(get("/api/teams")
                        .param("sort","hack,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_ARGUMENT"));
    }

    @Test
    @DisplayName("POST doublon acronyme -> 409")
    void duplicateAcronym() throws Exception {
        var req1 = new CreateTeamRequest("Team A","TA", new BigDecimal("10"), List.of());
        var req2 = new CreateTeamRequest("Team B","TA", new BigDecimal("20"), List.of());
        mockMvc.perform(post("/api/teams").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(req1)))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/teams").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(req2)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE"));
    }
}
