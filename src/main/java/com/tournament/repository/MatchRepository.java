package com.tournament.repository;

import com.tournament.entity.Match;
import com.tournament.enums.MatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {
    List<Match> findByTournamentId(Long tournamentId);
    List<Match> findByTournamentIdAndStatus(Long tournamentId, MatchStatus status);
    
    @Query("SELECT m FROM Match m WHERE m.tournament.id = :tournamentId AND m.status = 'COMPLETED'")
    List<Match> findCompletedMatchesByTournamentId(@Param("tournamentId") Long tournamentId);
}
