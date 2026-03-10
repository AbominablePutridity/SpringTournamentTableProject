package com.tournament.repository;

import com.tournament.entity.TournamentStanding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface TournamentStandingRepository extends JpaRepository<TournamentStanding, Long> {
    List<TournamentStanding> findByTournamentIdOrderByRankAsc(Long tournamentId);
    
    @Query("SELECT ts FROM TournamentStanding ts WHERE ts.tournament.id = :tournamentId AND ts.player.id = :playerId")
    Optional<TournamentStanding> findByTournamentIdAndPlayerId(@Param("tournamentId") Long tournamentId, @Param("playerId") Long playerId);
    
    void deleteByTournamentId(Long tournamentId);
}
