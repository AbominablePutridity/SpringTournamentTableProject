package com.tournament.dto;

import com.tournament.enums.MatchStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MatchDTO {
    private Long id;
    @NotNull
    private Long tournamentId;
    @NotNull
    private Long player1Id;
    @NotNull
    private Long player2Id;
    private Long winnerId;
    @NotNull
    private Long judgeId;
    private LocalDateTime matchDate;
    private String score;
    private MatchStatus status;
}
