package com.tournament.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StandingDTO {
    private Long id;
    private Long playerId;
    private String playerName;
    private String playerCountry;
    private Integer wins;
    private Integer losses;
    private Integer points;
    private Integer rank;
}
