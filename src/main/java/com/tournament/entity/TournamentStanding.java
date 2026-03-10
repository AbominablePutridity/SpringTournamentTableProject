package com.tournament.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tournament_standings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TournamentStanding {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_id", nullable = false)
    private Tournament tournament;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @Column(nullable = false)
    private Integer wins;

    @Column(nullable = false)
    private Integer losses;

    @Column(nullable = false)
    private Integer points;

    @Column(nullable = false)
    private Integer rank;
}
