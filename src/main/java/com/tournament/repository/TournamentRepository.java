package com.tournament.repository;

import com.tournament.entity.Tournament;
import com.tournament.enums.TournamentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TournamentRepository extends JpaRepository<Tournament, Long> {
    List<Tournament> findByStatus(TournamentStatus status);
}
