package org.example.football.dto;

import java.math.BigDecimal;
import java.util.List;

/** DTO de lecture d'une équipe. */
public record TeamDto(Long id, String name, String acronym, BigDecimal budget, List<PlayerDto> players) {}

