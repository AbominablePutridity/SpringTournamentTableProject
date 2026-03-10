package com.tournament.controller;

import com.tournament.dto.*;
import com.tournament.entity.Judge;
import com.tournament.service.JudgeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/judges")
@RequiredArgsConstructor
public class JudgeController {
    private final JudgeService judgeService;

    @GetMapping
    public ResponseEntity<List<Judge>> findAll() {
        return ResponseEntity.ok(judgeService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Judge> findById(@PathVariable Long id) {
        return ResponseEntity.ok(judgeService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Judge> create(@Valid @RequestBody JudgeDTO dto) {
        return ResponseEntity.ok(judgeService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Judge> update(@PathVariable Long id, @Valid @RequestBody JudgeDTO dto) {
        return ResponseEntity.ok(judgeService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        judgeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
