package com.tournament.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MatchResultDTO {
    @NotNull
    private Long winnerId;
    private String score;
}
