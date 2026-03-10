package com.tournament.controller;

import com.tournament.dto.*;
import com.tournament.entity.Match;
import com.tournament.service.MatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {
    private final MatchService matchService;

    @GetMapping
    public ResponseEntity<List<Match>> findAll() {
        return ResponseEntity.ok(matchService.findAll());
    }

    @GetMapping("/tournament/{tournamentId}")
    public ResponseEntity<List<Match>> findByTournament(@PathVariable Long tournamentId) {
        return ResponseEntity.ok(matchService.findByTournament(tournamentId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Match> findById(@PathVariable Long id) {
        return ResponseEntity.ok(matchService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'JUDGE')")
    public ResponseEntity<Match> create(@Valid @RequestBody MatchDTO dto) {
        return ResponseEntity.ok(matchService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'JUDGE')")
    public ResponseEntity<Match> update(@PathVariable Long id, @Valid @RequestBody MatchDTO dto) {
        return ResponseEntity.ok(matchService.update(id, dto));
    }

    @PutMapping("/{id}/result")
    @PreAuthorize("hasRole('JUDGE')")
    public ResponseEntity<Match> setResult(@PathVariable Long id, @Valid @RequestBody MatchResultDTO dto) {
        return ResponseEntity.ok(matchService.setResult(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        matchService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
