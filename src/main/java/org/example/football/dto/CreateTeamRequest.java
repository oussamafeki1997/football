package org.example.football.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

/** DTO de création d'équipe. */
public record CreateTeamRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 10) String acronym,
        @NotNull @Digits(integer = 17, fraction = 2) @DecimalMin("0.00") BigDecimal budget,
        @Valid List<CreatePlayerRequest> players
) {
    public record CreatePlayerRequest(@NotBlank @Size(max = 120) String name,
                                      @NotBlank @Size(max = 50) String position) {}
}

