package com.tournament.service;

import com.tournament.dto.*;
import com.tournament.entity.*;
import com.tournament.enums.MatchStatus;
import com.tournament.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchService {
    private final MatchRepository matchRepository;
    private final TournamentRepository tournamentRepository;
    private final PlayerRepository playerRepository;
    private final JudgeRepository judgeRepository;
    private final TournamentService tournamentService;

    public List<Match> findAll() {
        return matchRepository.findAll();
    }

    public List<Match> findByTournament(Long tournamentId) {
        return matchRepository.findByTournamentId(tournamentId);
    }

    public Match findById(Long id) {
        return matchRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Match not found"));
    }

    public Match create(MatchDTO dto) {
        Tournament tournament = tournamentRepository.findById(dto.getTournamentId())
                .orElseThrow(() -> new RuntimeException("Tournament not found"));
        Player player1 = playerRepository.findById(dto.getPlayer1Id())
                .orElseThrow(() -> new RuntimeException("Player 1 not found"));
        Player player2 = playerRepository.findById(dto.getPlayer2Id())
                .orElseThrow(() -> new RuntimeException("Player 2 not found"));
        Judge judge = judgeRepository.findById(dto.getJudgeId())
                .orElseThrow(() -> new RuntimeException("Judge not found"));

        if (dto.getPlayer1Id().equals(dto.getPlayer2Id())) {
            throw new RuntimeException("Player 1 and Player 2 must be different");
        }

        Match match = Match.builder()
                .tournament(tournament)
                .player1(player1)
                .player2(player2)
                .judge(judge)
                .matchDate(dto.getMatchDate())
                .score(dto.getScore())
                .status(MatchStatus.SCHEDULED)
                .build();
        return matchRepository.save(match);
    }

    public Match update(Long id, MatchDTO dto) {
        Match match = findById(id);
        
        if (dto.getTournamentId() != null) {
            match.setTournament(tournamentRepository.findById(dto.getTournamentId())
                    .orElseThrow(() -> new RuntimeException("Tournament not found")));
        }
        if (dto.getPlayer1Id() != null) {
            match.setPlayer1(playerRepository.findById(dto.getPlayer1Id())
                    .orElseThrow(() -> new RuntimeException("Player 1 not found")));
        }
        if (dto.getPlayer2Id() != null) {
            match.setPlayer2(playerRepository.findById(dto.getPlayer2Id())
                    .orElseThrow(() -> new RuntimeException("Player 2 not found")));
        }
        if (dto.getJudgeId() != null) {
            match.setJudge(judgeRepository.findById(dto.getJudgeId())
                    .orElseThrow(() -> new RuntimeException("Judge not found")));
        }
        
        match.setMatchDate(dto.getMatchDate());
        match.setScore(dto.getScore());
        if (dto.getStatus() != null) {
            match.setStatus(dto.getStatus());
        }
        
        return matchRepository.save(match);
    }

    @Transactional
    public Match setResult(Long id, MatchResultDTO dto) {
        Match match = findById(id);
        
        Player winner = playerRepository.findById(dto.getWinnerId())
                .orElseThrow(() -> new RuntimeException("Winner not found"));
        
        if (!winner.getId().equals(match.getPlayer1().getId()) && 
            !winner.getId().equals(match.getPlayer2().getId())) {
            throw new RuntimeException("Winner must be one of the match players");
        }

        match.setWinner(winner);
        match.setScore(dto.getScore());
        match.setStatus(MatchStatus.COMPLETED);
        
        Match savedMatch = matchRepository.save(match);
        
        tournamentService.recalculateStandings(match.getTournament().getId());
        
        return savedMatch;
    }

    public void delete(Long id) {
        matchRepository.deleteById(id);
    }
}
