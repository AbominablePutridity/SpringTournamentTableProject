package com.tournament.service;

import com.tournament.dto.*;
import com.tournament.entity.*;
import com.tournament.enums.MatchStatus;
import com.tournament.enums.TournamentStatus;
import com.tournament.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TournamentService {
    private final TournamentRepository tournamentRepository;
    private final TournamentStandingRepository standingRepository;
    private final MatchRepository matchRepository;
    private final PlayerRepository playerRepository;

    public List<Tournament> findAll() {
        return tournamentRepository.findAll();
    }

    public Tournament findById(Long id) {
        return tournamentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tournament not found"));
    }

    public Tournament create(TournamentDTO dto) {
        Tournament tournament = Tournament.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .status(TournamentStatus.ACTIVE)
                .build();
        return tournamentRepository.save(tournament);
    }

    public Tournament update(Long id, TournamentDTO dto) {
        Tournament tournament = findById(id);
        tournament.setName(dto.getName());
        tournament.setDescription(dto.getDescription());
        tournament.setStartDate(dto.getStartDate());
        tournament.setEndDate(dto.getEndDate());
        if (dto.getStatus() != null) {
            tournament.setStatus(dto.getStatus());
        }
        return tournamentRepository.save(tournament);
    }

    public void delete(Long id) {
        tournamentRepository.deleteById(id);
    }

    @Transactional
    public List<StandingDTO> recalculateStandings(Long tournamentId) {
        Tournament tournament = findById(tournamentId);
        List<Match> completedMatches = matchRepository.findCompletedMatchesByTournamentId(tournamentId);

        standingRepository.deleteByTournamentId(tournamentId);

        Map<Long, PlayerStats> statsMap = completedMatches.stream()
                .filter(m -> m.getWinner() != null)
                .collect(Collectors.toMap(
                        m -> m.getPlayer1().getId(),
                        m -> new PlayerStats(m.getPlayer1()),
                        (existing, newVal) -> {
                            existing.merge(newVal);
                            return existing;
                        }
                ));

        completedMatches.stream()
                .filter(m -> m.getWinner() != null)
                .forEach(m -> {
                    statsMap.computeIfAbsent(m.getPlayer2().getId(), k -> new PlayerStats(m.getPlayer2()));
                });

        completedMatches.forEach(m -> {
            if (m.getWinner() != null) {
                PlayerStats winnerStats = statsMap.get(m.getWinner().getId());
                if (winnerStats != null) {
                    winnerStats.addWin();
                }

                Player loser = m.getWinner().getId().equals(m.getPlayer1().getId()) 
                        ? m.getPlayer2() 
                        : m.getPlayer1();
                PlayerStats loserStats = statsMap.get(loser.getId());
                if (loserStats != null) {
                    loserStats.addLoss();
                }
            }
        });

        List<TournamentStanding> standings = statsMap.values().stream()
                .map(stats -> {
                    int rank = 0;
                    return TournamentStanding.builder()
                            .tournament(tournament)
                            .player(stats.getPlayer())
                            .wins(stats.getWins())
                            .losses(stats.getLosses())
                            .points(stats.getPoints())
                            .rank(rank)
                            .build();
                })
                .collect(Collectors.toList());

        standings.sort((a, b) -> {
            int pointsCompare = b.getPoints() - a.getPoints();
            if (pointsCompare != 0) return pointsCompare;
            return b.getWins() - a.getWins();
        });

        for (int i = 0; i < standings.size(); i++) {
            standings.get(i).setRank(i + 1);
        }

        standingRepository.saveAll(standings);

        return standings.stream()
                .map(this::toStandingDTO)
                .collect(Collectors.toList());
    }

    public List<StandingDTO> getStandings(Long tournamentId) {
        return standingRepository.findByTournamentIdOrderByRankAsc(tournamentId)
                .stream()
                .map(this::toStandingDTO)
                .collect(Collectors.toList());
    }

    private StandingDTO toStandingDTO(TournamentStanding standing) {
        return StandingDTO.builder()
                .id(standing.getId())
                .playerId(standing.getPlayer().getId())
                .playerName(standing.getPlayer().getName())
                .playerCountry(standing.getPlayer().getCountry())
                .wins(standing.getWins())
                .losses(standing.getLosses())
                .points(standing.getPoints())
                .rank(standing.getRank())
                .build();
    }

    private static class PlayerStats {
        private final Player player;
        private int wins = 0;
        private int losses = 0;

        public PlayerStats(Player player) {
            this.player = player;
        }

        public void addWin() {
            wins++;
        }

        public void addLoss() {
            losses++;
        }

        public void merge(PlayerStats other) {
            this.wins += other.wins;
            this.losses += other.losses;
        }

        public int getWins() { return wins; }
        public int getLosses() { return losses; }
        public int getPoints() { return wins * 3; }
        public Player getPlayer() { return player; }
    }
}
